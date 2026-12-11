/*
 * Copyright (c) 2019 VUmc/KWF TraIT2Health-RI
 *
 * This file is part of iCRFGenerator
 *
 * iCRFGenerator is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * iCRFGenerator is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with iCRFGenerator. If not, see <http://www.gnu.org/licenses/>
 */

package icrfgenerator.gui.wizard.selectdatasets;

import atlantafx.base.controls.Message;
import atlantafx.base.theme.Styles;
import icrfgenerator.codebook.CodebookManager;
import icrfgenerator.gui.i18n.I18N;
import icrfgenerator.gui.shell.WizardStep;
import icrfgenerator.settings.runsettings.RunSettings;
import icrfgenerator.utils.GUIUtils;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.material2.Material2AL;
import org.kordamp.ikonli.material2.Material2MZ;


import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SelectDatasetsPage extends WizardStep {
    private static final Logger logger = LogManager.getLogger(SelectDatasetsPage.class.getName());
    private static final Map<String, Tab> tabMap = new HashMap<>();
    private static RunSettings runSettings;

    private final CodebookManager codebookManager = CodebookManager.getInstance();
    private final Message overlappingLanguagesMessage = new Message();

    // boolean property which we use to check whether we can proceed to the next page
    private static final BooleanProperty mayNotProceed = new SimpleBooleanProperty();

    /**
     * reset page statics
     */
    public static void reset(){
        tabMap.clear();
        runSettings = RunSettings.getInstance();
    }

    public SelectDatasetsPage(){
        bindMayNotProceed(mayNotProceed);
    }

    /**
     * create a new tab for a codebook
     * @param codebook codebook name
     * @return new tab for codebook
     */
    private Tab createNewTab(String codebook){
        Tab tab = new Tab(codebook);
        tab.setId(codebook);
        tab.setClosable(false);

        ScrollPane scrollPane = new ScrollPane(createVersionLanguagesPane(codebook));
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("plain-scroll");
        tab.setContent(scrollPane);
        return tab;
    }

    /**
     * starts codebook loading in the background to prevent an unresponsive UI
     */
    private void startLoadingTask(){
        // the background task
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() {
                codebookManager.updateCodebooksMetadata();
                return null;
            }
        };
        task.setOnSucceeded(event -> setSelectCodebookVersionsContent());
        task.setOnFailed(event -> {
            logger.error("Retrieving the codebook versions failed", task.getException());
            setFailedLoadingContent(task.getException());
        });
        Thread thread = new Thread(task, "load-codebook-metadata");
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * show a pane with an error message when loading fails due to e.g. a timeout
     */
    private void setFailedLoadingContent(Throwable problem){
        this.setContent(GUIUtils.createRetrievalErrorPane(problem, "pageSelectDatasetsErrorPane", this::buildPage));
        this.setHeaderText(I18N.getLanguageText("pageSelectDatasetsTitle"));
        setBusy(false);
        checkMayProceed();
    }

    /**
     * create the Select Items page once the codebooks have become available
     */
    private void setSelectCodebookVersionsContent(){
        List<String> selectedCodebooks = runSettings.getSelectedCodebooks();
        // create a new tab pane. This pane will contain one tab per codebook
        // each tab will contain the codebook versions and a box to select languages per codebook version
        TabPane newTabPane = new TabPane();
        newTabPane.getStyleClass().add(Styles.TABS_FLOATING);

        // retrieve existing tab / create a new tab for each selected codebook
        for(String codebook:selectedCodebooks){
            Tab tab = createNewTab(codebook);
            newTabPane.getTabs().add(tab);
            // something weird happening with the redraw when reentering the page. Apparently I can prevent this
            // by selecting the tab
            newTabPane.getSelectionModel().select(tab);
        }
        BorderPane borderPane = new BorderPane();
        borderPane.setCenter(newTabPane);

        updateOverlappingLanguagesLabel();
        BorderPane.setMargin(overlappingLanguagesMessage, new Insets(12, 0, 0, 0));
        borderPane.setBottom(overlappingLanguagesMessage);
        // set the content
        this.setContent(borderPane);

        // select the first tab
        newTabPane.getSelectionModel().selectFirst();

        setBusy(false);
        this.setHeaderText(I18N.getLanguageText("pageSelectDatasetsTitle"));

        checkMayProceed();
    }

    /**
     * create some loading awareness for the user
     */
    private void setLoadingContent(){
        // the loading card already says what is happening, so the page keeps its normal subtitle
        this.setHeaderText(I18N.getLanguageText("pageSelectDatasetsTitle"));
        this.setContent(GUIUtils.createLoadingPane(I18N.getLanguageText("loadingVersionsTitle"), runSettings.getSelectedCodebooks(), null));
    }

    /**
     * build the page content
     */
    private void buildPage(){
        setBusy(true);
        setLoadingContent();
        startLoadingTask();
    }

    /**
     * Creates a pane for a single codebook, with the versions available
     * Pre-selects the versions for the codebook that were selected previously
     * @param codebook Name of the codebook
     * @return the pane
     */
    private VBox createVersionLanguagesPane(String codebook){
        VBox list = new VBox();
        list.getStyleClass().add("dataset-list");
        List<String> datasetIdentifiers = codebookManager.getDatasetIdentifiers(codebook);

        List<String> codebookSelectedDatasetIds = runSettings.getCodebookSelectedDatasetIds(codebook);

        // for all datasets in the codebook
        for(String datasetIdentifier:datasetIdentifiers){
            // retrieve the version, name and date
            String datasetVersion = codebookManager.getDatasetVersion(codebook, datasetIdentifier);
            String datasetName = codebookManager.getDatasetName(codebook, datasetIdentifier);
            String datasetDate = codebookManager.getDatasetEffectiveDateFormattedString(codebook, datasetIdentifier);
            String dateString = datasetDate.equalsIgnoreCase("01-Jan-1900")?"":" ("+datasetDate+")";

            // create a checkbox
            CheckBox checkBox = new CheckBox();
            if(datasetName.length()>90) {
                checkBox.setText(datasetName.substring(0,89)+"..."+" - "+datasetVersion+dateString);
                GUIUtils.addTooltip(checkBox, datasetName);
            }
            else{
                checkBox.setText(datasetName+" - "+datasetVersion+dateString);
            }

            checkBox.setId(datasetIdentifier);

            addCheckboxListener(checkBox, codebook, datasetIdentifier);

            if(codebookSelectedDatasetIds.contains(datasetIdentifier)){
                checkBox.setSelected(true);
            }

            // show the dataset's languages below the checkbox
            List<String> simpleLanguagesList = codebookManager.getDatasetSimpleLanguages(codebook, datasetIdentifier);
            Collections.sort(simpleLanguagesList);
            Label languagesLabel = new Label(I18N.getLanguageText("pageSelectDatasetsLanguages")+" "+String.join(", ", simpleLanguagesList), new FontIcon(Material2MZ.TRANSLATE));
            languagesLabel.getStyleClass().addAll(Styles.TEXT_MUTED, Styles.TEXT_SMALL, "dataset-languages");

            VBox row = new VBox(4, checkBox, languagesLabel);
            row.getStyleClass().add("dataset-row");
            list.getChildren().add(row);
        }

        return list;
    }

    /**
     * add listener to the checkbox
     * @param checkBox  checkbox
     * @param codebook  codebook
     * @param datasetId id of the dataset
     */
    private void addCheckboxListener(CheckBox checkBox, String codebook, String datasetId){
        checkBox.setOnAction(event -> {
            // if the codebook datasetId is selected, enable the language selection box and update the runsettings accordingly
            if(checkBox.isSelected()){
                runSettings.addSelectedDataset(codebook, datasetId);
            }
            // if the codebook datasetId is selected, enable the language selection box and update the runsettings accordingly
            else{
                runSettings.removeSelectedDataset(codebook, datasetId);
            }
            updateOverlappingLanguagesLabel();
            checkMayProceed();
        });
    }

    /**
     * retrieve the overlapping languages for the selected codebooks and update the label to provide the information
     */
    private void updateOverlappingLanguagesLabel(){
        List<String> overlappingLanguages = runSettings.getOverlappingSimpleLanguages();
        Collections.sort(overlappingLanguages);

        overlappingLanguagesMessage.getStyleClass().removeAll(Styles.SUCCESS, Styles.WARNING);
        if(!runSettings.anyDatasetsSelected()){
            overlappingLanguagesMessage.setDescription(I18N.getLanguageText("pageSelectDatasetsOverlappingLanguagesNone1"));
            overlappingLanguagesMessage.setGraphic(new FontIcon(Material2AL.INFO));
        }
        else if(overlappingLanguages.size()==0){
            overlappingLanguagesMessage.setDescription(I18N.getLanguageText("pageSelectDatasetsOverlappingLanguagesNone2"));
            overlappingLanguagesMessage.setGraphic(new FontIcon(Material2AL.ERROR_OUTLINE));
            overlappingLanguagesMessage.getStyleClass().add(Styles.WARNING);
        }
        else {
            overlappingLanguagesMessage.setDescription(I18N.getLanguageText("pageSelectDatasetsOverlappingLanguages")+" "+ String.join(", ", overlappingLanguages));
            overlappingLanguagesMessage.setGraphic(new FontIcon(Material2AL.CHECK_CIRCLE));
            overlappingLanguagesMessage.getStyleClass().add(Styles.SUCCESS);
        }
    }

    /**
     * Check whether the user may proceed to the next page
     */
    private void checkMayProceed(){
        // the user is allowed to proceed if at least one dataset + language is selected
        if(runSettings.anyDatasetsSelected() && runSettings.getOverlappingSimpleLanguages().size()>0){
            mayNotProceed.setValue(false);
        }
        else{
            mayNotProceed.setValue(true);
        }
    }

    /**
     * things to do when we enter the page
     */
    @Override
    public void onEnter() {
        buildPage();
    }
}
