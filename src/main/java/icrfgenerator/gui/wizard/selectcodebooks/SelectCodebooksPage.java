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

package icrfgenerator.gui.wizard.selectcodebooks;

import atlantafx.base.controls.CustomTextField;
import atlantafx.base.controls.Spacer;
import atlantafx.base.theme.Styles;
import icrfgenerator.gui.i18n.I18N;
import icrfgenerator.gui.shell.WizardStep;
import icrfgenerator.settings.GlobalSettings;
import icrfgenerator.settings.runsettings.RunSettings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.material2.Material2AL;
import org.kordamp.ikonli.material2.Material2MZ;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SelectCodebooksPage extends WizardStep {
    private static final Logger logger = LogManager.getLogger(SelectCodebooksPage.class.getName());
    // boolean property which we use to check whether we can proceed to the next page
    private static final BooleanProperty mayNotProceed = new SimpleBooleanProperty();
    private static RunSettings runSettings;

    private List<CheckBox> checkboxList;
    private final List<HBox> rowList = new ArrayList<>();
    private final Label selectedCountLabel = new Label();

    public SelectCodebooksPage(){
        bindMayNotProceed(mayNotProceed);
        this.setHeaderText(I18N.getLanguageText("pageSelectCodebooksTitle")+" "+runSettings.getEDC().getEDCName()+" CRF");
        createContent();
    }

    /**
     * reset things
     */
    public static void reset(){
        runSettings = RunSettings.getInstance();
    }

    /**
     * create the content of this page
     */
    private void createContent(){
        BorderPane borderPane = new BorderPane();
        borderPane.setTop(createToolbar());
        borderPane.setCenter(createCodebookCheckboxes());
        // set the content
        this.setContent(borderPane);
        checkMayProceed();
    }

    /**
     * creates a toolbar with a filter field, the clear button and the advanced search
     * @return the toolbar
     */
    private Node createToolbar(){
        CustomTextField filterField = new CustomTextField();
        filterField.setPromptText(I18N.getLanguageText("pageSelectCodebooksFilter"));
        filterField.setLeft(new FontIcon(Material2MZ.SEARCH));
        filterField.setPrefWidth(320);
        filterField.textProperty().addListener((observable, oldValue, newValue) -> filterRows(newValue));

        Button clearButton = new Button(I18N.getLanguageText("pageSelectCodebooksClearSelection"), new FontIcon(Material2AL.CLEAR_ALL));
        clearButton.getStyleClass().add(Styles.FLAT);
        clearButton.setOnAction(e->clearSelection());
        Button searchButton = new Button(I18N.getLanguageText("pageSelectCodebooksSearchCodebooks"), new FontIcon(Material2AL.FILTER_LIST));
        searchButton.getStyleClass().add(Styles.BUTTON_OUTLINED);
        searchButton.setOnAction(e->searchCodebooks());

        selectedCountLabel.getStyleClass().add(Styles.TEXT_MUTED);

        HBox hBox = new HBox(8, filterField, selectedCountLabel, new Spacer(), clearButton, searchButton);
        hBox.setAlignment(Pos.CENTER_LEFT);
        hBox.getStyleClass().add("page-toolbar");
        return hBox;
    }

    /**
     * only show the codebooks whose name contains the filter text
     * @param filter the filter text
     */
    private void filterRows(String filter){
        String lowerCaseFilter = filter == null ? "" : filter.toLowerCase(Locale.ROOT).trim();
        for(HBox row : rowList){
            boolean visible = lowerCaseFilter.isEmpty() || row.getId().toLowerCase(Locale.ROOT).contains(lowerCaseFilter);
            row.setVisible(visible);
            row.setManaged(visible);
        }
    }

    /**
     * clear all selected codebooks
     */
    private void clearSelection(){
        checkboxList.stream().filter(CheckBox::isSelected).forEach(e->{
            e.setSelected(false);
            runSettings.removeSelectedCodebook(e.getText());
        });
        checkMayProceed();
    }

    /**
     * open the codebook search page
     */
    private void searchCodebooks(){
        // show the searchpage and update the selection if necessary
        CodebooksSearchPage codebooksSearchPage = new CodebooksSearchPage();
        codebooksSearchPage.showAndWait()
                .filter(response -> response == ButtonType.OK)
                .ifPresent(response -> updateSelection(codebooksSearchPage.getSelectedCodebookNames()));

    }

    /**
     * update the codebook selection
     * @param codebookNames the new list of selected codebooks
     */
    private void updateSelection(List<String> codebookNames){
        clearSelection();
        checkboxList.stream().filter(e->codebookNames.contains(e.getText())).forEach(e->{
            e.setSelected(true);
            runSettings.addSelectedCodebook(e.getText());
        });
        checkMayProceed();
    }

    /**
     * create checkboxes for all known codebooks
     */
    private Node createCodebookCheckboxes(){
        checkboxList = new ArrayList<>();
        rowList.clear();
        VBox list = new VBox();
        list.getStyleClass().add("codebook-list");

        // retrieve all known codebooks and the codebooks that were selected
        List<String> codebookList = GlobalSettings.getCodebookNames();
        List<String> previouslySelectedCodebooksList = runSettings.getSelectedCodebooks();
        // add a row for each: checkbox, source badge and a link to the codebook online
        for (String codebook : codebookList) {
            CheckBox checkBox = new CheckBox(codebook);
            checkBox.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(checkBox, Priority.ALWAYS);
            checkboxList.add(checkBox);

            // select it if previously selected
            if (previouslySelectedCodebooksList.contains(codebook)) {
                checkBox.setSelected(true);
            }

            // add an event to it
            addCheckBoxEvent(checkBox);

            HBox row = new HBox(10, checkBox, createSourceBadge(codebook), createLinkButton(codebook));
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("codebook-row");
            row.setId(codebook);
            rowList.add(row);
            list.getChildren().add(row);
        }
        ScrollPane scrollPane = new ScrollPane(list);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("list-card");
        return scrollPane;
    }

    /**
     * create a badge showing the codebook's source (e.g. ART-DECOR, openEHR)
     * @param codebook name of the codebook
     * @return the badge
     */
    private Label createSourceBadge(String codebook){
        String source = GlobalSettings.getSource(codebook);
        Label badge = new Label(source);
        badge.getStyleClass().addAll("source-badge", "source-" + source.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", ""));
        return badge;
    }

    /**
     * create a button which opens the codebook online
     * @param codebook name of the codebook
     * @return the button
     */
    private Button createLinkButton(String codebook){
        Button button = new Button(null, new FontIcon(Material2MZ.OPEN_IN_NEW));
        button.getStyleClass().addAll(Styles.BUTTON_ICON, Styles.FLAT, Styles.SMALL);
        button.setTooltip(new Tooltip(I18N.getLanguageText("pageSelectCodebooksOpenOnline")));
        button.setOnAction(event -> {
            try {
                Desktop.getDesktop().browse(new URI(GlobalSettings.getOnlineURLString(codebook)));
            } catch (IOException | URISyntaxException | UnsupportedOperationException e) {
                logger.error("There was an issue browsing to the following URI: "+GlobalSettings.getOnlineURLString(codebook));
            }
        });
        return button;
    }

    /**
     * add an event to a checkbox when it is selected / deselected
     * @param checkBox the checkbox to which the event is added
     */
    private void addCheckBoxEvent(CheckBox checkBox){
        checkBox.setOnAction(event -> {
            if(checkBox.isSelected()){
                runSettings.addSelectedCodebook(checkBox.getText());
            }
            else{
                runSettings.removeSelectedCodebook(checkBox.getText());
            }
            checkMayProceed();
        });
    }

    /**
     * check whether a user may proceed to the next page
     * this is based on whether there is at least one selected codebook
     */
    private void checkMayProceed(){
        int nrSelected = runSettings.getSelectedCodebooks().size();
        mayNotProceed.setValue(nrSelected == 0);
        selectedCountLabel.setText(nrSelected + " " + I18N.getLanguageText("pageSelectCodebooksSelected"));
    }
}
