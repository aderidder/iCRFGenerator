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

package icrfgenerator.gui.shell;

import atlantafx.base.controls.Spacer;
import atlantafx.base.theme.Styles;
import icrfgenerator.edc.EDCFactory;
import icrfgenerator.edc.edc.EDC;
import icrfgenerator.edc.edc.edcspecificpane.edccodelistpane.CodelistPane;
import icrfgenerator.gui.AboutWindow;
import icrfgenerator.gui.SettingsWindow;
import icrfgenerator.gui.i18n.I18N;
import icrfgenerator.gui.wizard.selectcodebooks.SelectCodebooksPage;
import icrfgenerator.gui.wizard.selectdatasets.SelectDatasetsPage;
import icrfgenerator.gui.wizard.selectitems.SelectItemsPage;
import icrfgenerator.gui.wizard.selectlanguages.SelectLanguagesPage;
import icrfgenerator.gui.wizard.summarypage.SummaryPage;
import icrfgenerator.resourcemanagement.ResourceManager;
import icrfgenerator.settings.runsettings.RunSettings;
import icrfgenerator.utils.TextAreaAppender;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.value.ChangeListener;
import javafx.concurrent.Task;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Screen;
import javafx.stage.Stage;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.material2.Material2AL;
import org.kordamp.ikonli.material2.Material2MZ;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * The application's main window: a header, a sidebar with the steps, the current step's content, a collapsible
 * log panel and a footer with the navigation buttons.
 */
public class AppShell {
    private static final Logger logger = LogManager.getLogger(AppShell.class.getName());
    private static final PseudoClass CURRENT = PseudoClass.getPseudoClass("current");
    private static final PseudoClass DONE = PseudoClass.getPseudoClass("done");
    private static final PseudoClass COMPACT = PseudoClass.getPseudoClass("compact");
    // below this window width the sidebar only shows the step icons
    private static final double COMPACT_WIDTH = 1100;

    private static final List<String> stepTitleKeys = List.of("stepEdc", "stepCodebooks", "stepDatasets", "stepLanguages", "stepItems", "stepSummary");
    private static final List<Ikon> stepIcons = List.of(Material2AL.APPS, Material2AL.LIBRARY_BOOKS, Material2MZ.STORAGE, Material2MZ.TRANSLATE, Material2AL.ACCOUNT_TREE, Material2AL.FACT_CHECK);

    private final Stage stage;
    private final List<WizardStep> steps = new ArrayList<>();
    private final List<Button> stepButtons = new ArrayList<>();
    private final IntegerProperty currentIndex = new SimpleIntegerProperty(0);
    private final BooleanProperty generating = new SimpleBooleanProperty(false);
    private final BooleanProperty compact = new SimpleBooleanProperty(false);

    private WizardStep currentStep;
    private final ChangeListener<Node> contentListener = (observable, oldValue, newValue) -> showContent(newValue);
    private final ChangeListener<Boolean> busyListener = (observable, oldValue, newValue) -> updateStepButtons();
    private BooleanBinding busyBinding;

    // ui parts that are updated when navigating
    private StackPane contentHolder;
    private Label pageTitle;
    private Label pageSubtitle;
    private Label edcBadge;
    private Label statusLabel;
    private Button backButton;
    private Button nextButton;
    private Button generateButton;
    private ToggleButton logToggle;
    private TextArea logArea;

    public AppShell(Stage stage){
        this.stage = stage;
    }

    /**
     * build and show the main window
     */
    public void show(){
        UiTheme.setMainWindow(stage);

        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        double width = Math.min(1440, Math.max(960, screen.getWidth() * 0.85));
        double height = Math.min(920, Math.max(600, screen.getHeight() * 0.85));

        Scene scene = new Scene(buildUi(), width, height);
        UiTheme.styleScene(scene);
        compact.bind(scene.widthProperty().lessThan(COMPACT_WIDTH));

        stage.setScene(scene);
        stage.setMinWidth(960);
        stage.setMinHeight(600);
        stage.setTitle(I18N.getLanguageText("mainPageTitle"));
        // the Registry in a Box symbol on a navy tile, in several sizes, so the OS can pick a sharp one
        // (title bar, taskbar, alt-tab). Generated from the paths in images/rib_logo.svg
        for(int size : new int[]{16, 24, 32, 48, 64, 128, 256}){
            stage.getIcons().add(ResourceManager.getResourceImage("app-icon-" + size + ".png"));
        }
        stage.show();
    }

    /**
     * (re)build the complete user interface; the wizard starts at the EDC step
     * @return the root node
     */
    private Parent buildUi(){
        steps.clear();
        stepButtons.clear();
        currentStep = null;
        steps.add(new EdcStep(this::onEdcSelected));

        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");
        root.setTop(createHeader());
        root.setLeft(createSidebar());
        root.setCenter(createMain());
        root.setBottom(createFooter());

        goTo(0);
        return root;
    }

    /**
     * when an EDC is selected, a new set of run settings is created and the other steps are (re)created
     * @param edcName name of the EDC
     */
    private void onEdcSelected(String edcName){
        EDCFactory.generateEDC(edcName);
        resetSteps();
        edcBadge.setText(edcName);
        edcBadge.setVisible(true);
        setStatus("", null);
    }

    /**
     * reset the steps after the EDC changed. Replaces the former GUIWizard.resetWizard()
     */
    private void resetSteps(){
        SelectCodebooksPage.reset();
        SelectDatasetsPage.reset();
        SelectLanguagesPage.reset();
        SelectItemsPage.reset();
        CodelistPane.reset();

        WizardStep edcStep = steps.get(0);
        steps.clear();
        steps.add(edcStep);
        steps.add(new SelectCodebooksPage());
        steps.add(new SelectDatasetsPage());
        steps.add(new SelectLanguagesPage());
        steps.add(new SelectItemsPage());
        steps.add(new SummaryPage());
        updateStepButtons();
    }

    /* ----------------------------------------------------------------------------------------------------------
     * layout
     * ---------------------------------------------------------------------------------------------------------- */

    private Node createHeader(){
        // the Registry in a Box logo (vector symbol + name) and a divider between the logo and the title
        RibLogo logo = new RibLogo(34);
        Region divider = new Region();
        divider.getStyleClass().add("header-divider");

        Label title = new Label(I18N.getLanguageText("shellTitle"));
        title.getStyleClass().addAll(Styles.TITLE_3, "app-title");
        Label subtitle = new Label(I18N.getLanguageText("mainPageTitle"));
        subtitle.getStyleClass().add("app-subtitle");
        VBox titles = new VBox(0, title, subtitle);
        titles.setAlignment(Pos.CENTER_LEFT);

        edcBadge = new Label();
        edcBadge.getStyleClass().add("edc-badge");
        edcBadge.setGraphic(new FontIcon(Material2AL.APPS));
        edcBadge.setVisible(false);

        Button themeButton = iconButton(UiTheme.darkProperty().get() ? Material2MZ.WB_SUNNY : Material2MZ.NIGHTS_STAY, I18N.getLanguageText("shellToggleTheme"));
        themeButton.setOnAction(event -> {
            UiTheme.setDark(!UiTheme.darkProperty().get());
            ((FontIcon) themeButton.getGraphic()).setIconCode(UiTheme.darkProperty().get() ? Material2MZ.WB_SUNNY : Material2MZ.NIGHTS_STAY);
        });

        Button settingsButton = iconButton(Material2MZ.SETTINGS, I18N.getLanguageText("mainSettingsLink"));
        settingsButton.setOnAction(event -> openSettings());

        Button helpButton = iconButton(Material2AL.HELP_OUTLINE, I18N.getLanguageText("mainHelpLink"));
        helpButton.setOnAction(event -> showHelp());

        Button aboutButton = iconButton(Material2AL.INFO, I18N.getLanguageText("mainAboutLink"));
        aboutButton.setOnAction(event -> AboutWindow.showAbout());

        HBox header = new HBox(14, logo, divider, titles, new Spacer(), edcBadge, themeButton, settingsButton, helpButton, aboutButton);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("app-header");
        return header;
    }

    private Node createSidebar(){
        VBox sidebar = new VBox(4);
        sidebar.getStyleClass().add("step-sidebar");

        Label stepsLabel = new Label(I18N.getLanguageText("shellSteps"));
        stepsLabel.getStyleClass().addAll("sidebar-caption", Styles.TEXT_CAPTION, Styles.TEXT_MUTED);
        stepsLabel.visibleProperty().bind(compact.not());
        stepsLabel.managedProperty().bind(compact.not());
        sidebar.getChildren().add(stepsLabel);

        for(int i = 0; i < stepTitleKeys.size(); i++){
            Button stepButton = createStepButton(i);
            stepButtons.add(stepButton);
            sidebar.getChildren().add(stepButton);
        }
        compact.addListener((observable, oldValue, newValue) -> sidebar.pseudoClassStateChanged(COMPACT, newValue));
        sidebar.pseudoClassStateChanged(COMPACT, compact.get());
        return sidebar;
    }

    private Button createStepButton(int index){
        Label number = new Label(Integer.toString(index + 1));
        number.getStyleClass().add("step-number");
        FontIcon check = new FontIcon(Material2AL.CHECK);
        check.getStyleClass().add("step-check");
        StackPane badge = new StackPane(number, check);
        badge.getStyleClass().add("step-badge");

        FontIcon icon = new FontIcon(stepIcons.get(index));
        icon.getStyleClass().add("step-icon");
        icon.visibleProperty().bind(compact.not());
        icon.managedProperty().bind(compact.not());

        Label title = new Label(I18N.getLanguageText(stepTitleKeys.get(index)));
        title.getStyleClass().add("step-title");
        title.visibleProperty().bind(compact.not());
        title.managedProperty().bind(compact.not());

        HBox graphic = new HBox(10, badge, icon, title);
        graphic.setAlignment(Pos.CENTER_LEFT);

        Button button = new Button();
        button.setGraphic(graphic);
        button.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        button.setMaxWidth(Double.MAX_VALUE);
        button.getStyleClass().add("step-item");
        button.setTooltip(new Tooltip(I18N.getLanguageText(stepTitleKeys.get(index))));
        button.setOnAction(event -> goTo(index));
        return button;
    }

    private Node createMain(){
        // title and subtitle on one line, e.g. "Items - Select items for your REDCap CRF", to save vertical space
        pageTitle = new Label();
        pageTitle.getStyleClass().addAll(Styles.TITLE_3, "page-title");
        pageTitle.setMinWidth(Region.USE_PREF_SIZE);
        Label separator = new Label("—");
        separator.getStyleClass().addAll(Styles.TEXT_MUTED, "page-title-separator");
        separator.setMinWidth(Region.USE_PREF_SIZE);
        pageSubtitle = new Label();
        pageSubtitle.getStyleClass().addAll(Styles.TEXT_MUTED, "page-subtitle");
        pageSubtitle.setMinWidth(0);
        separator.visibleProperty().bind(pageSubtitle.textProperty().isNotEmpty());
        HBox pageHeader = new HBox(10, pageTitle, separator, pageSubtitle);
        pageHeader.setAlignment(Pos.BASELINE_LEFT);
        pageHeader.getStyleClass().add("page-header");

        contentHolder = new StackPane();
        contentHolder.getStyleClass().add("page-content");
        VBox.setVgrow(contentHolder, Priority.ALWAYS);

        VBox main = new VBox(pageHeader, contentHolder, createLogPanel());
        main.getStyleClass().add("main-area");
        return main;
    }

    private Node createLogPanel(){
        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setWrapText(true);
        logArea.getStyleClass().add("log-area");
        logArea.setPrefRowCount(7);
        TextAreaAppender.setTextArea(logArea);

        Label title = new Label(I18N.getLanguageText("shellLog"));
        title.getStyleClass().add(Styles.TEXT_BOLD);
        Button clearButton = new Button(I18N.getLanguageText("mainClearButton"), new FontIcon(Material2AL.CLEAR_ALL));
        clearButton.getStyleClass().addAll(Styles.FLAT, Styles.SMALL);
        clearButton.setOnAction(event -> logArea.clear());

        HBox logHeader = new HBox(8, title, new Spacer(), clearButton);
        logHeader.setAlignment(Pos.CENTER_LEFT);

        VBox logPanel = new VBox(6, logHeader, logArea);
        logPanel.getStyleClass().add("log-panel");
        return logPanel;
    }

    private Node createFooter(){
        logToggle = new ToggleButton(I18N.getLanguageText("shellShowLog"), new FontIcon(Material2AL.ARTICLE));
        logToggle.getStyleClass().add(Styles.FLAT);
        // the log panel is the last child of the main area
        Node logPanel = ((VBox) contentHolder.getParent()).getChildren().get(2);
        logPanel.visibleProperty().bind(logToggle.selectedProperty());
        logPanel.managedProperty().bind(logToggle.selectedProperty());

        statusLabel = new Label();
        statusLabel.getStyleClass().add("status-label");
        statusLabel.setWrapText(false);
        statusLabel.setMinWidth(0);
        HBox.setHgrow(statusLabel, Priority.SOMETIMES);

        backButton = new Button(I18N.getLanguageText("BACK_PREVIOUS"), new FontIcon(Material2AL.ARROW_BACK));
        backButton.setOnAction(event -> goTo(currentIndex.get() - 1));

        nextButton = new Button(I18N.getLanguageText("NEXT_FORWARD"), new FontIcon(Material2AL.ARROW_FORWARD));
        nextButton.setContentDisplay(ContentDisplay.RIGHT);
        nextButton.getStyleClass().add(Styles.ACCENT);
        nextButton.setOnAction(event -> goTo(currentIndex.get() + 1));

        generateButton = new Button(I18N.getLanguageText("shellGenerate"), new FontIcon(Material2MZ.SAVE_ALT));
        generateButton.getStyleClass().add("cta");
        generateButton.setDefaultButton(false);
        generateButton.setOnAction(event -> generate());

        HBox footer = new HBox(10, logToggle, statusLabel, new Spacer(), backButton, nextButton, generateButton);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.getStyleClass().add("app-footer");
        return footer;
    }

    private Button iconButton(Ikon ikon, String tooltip){
        Button button = new Button(null, new FontIcon(ikon));
        button.getStyleClass().addAll(Styles.BUTTON_ICON, Styles.FLAT);
        button.setTooltip(new Tooltip(tooltip));
        return button;
    }

    /* ----------------------------------------------------------------------------------------------------------
     * navigation
     * ---------------------------------------------------------------------------------------------------------- */

    /**
     * make another step the current step
     * @param index index of the step
     */
    void goTo(int index){
        if(index < 0 || index >= steps.size()){
            return;
        }
        if(currentStep != null){
            currentStep.contentProperty().removeListener(contentListener);
            if(index != currentIndex.get()) {
                currentStep.onExit();
            }
        }

        currentIndex.set(index);
        currentStep = steps.get(index);
        currentStep.contentProperty().addListener(contentListener);

        pageTitle.setText(I18N.getLanguageText(stepTitleKeys.get(index)));
        pageSubtitle.textProperty().bind(currentStep.headerTextProperty());

        currentStep.onEnter();
        showContent(currentStep.contentProperty().get());
        bindNavigation();
        updateStepButtons();
    }

    void next(){
        goTo(currentIndex.get() + 1);
    }

    void back(){
        goTo(currentIndex.get() - 1);
    }

    int currentStepIndex(){
        return currentIndex.get();
    }

    Stage getStage(){
        return stage;
    }

    private void showContent(Node content){
        if(content == null){
            contentHolder.getChildren().clear();
        }
        else {
            contentHolder.getChildren().setAll(content);
        }
    }

    /**
     * (re)bind the navigation buttons to the current step
     */
    private void bindNavigation(){
        if(busyBinding != null){
            busyBinding.removeListener(busyListener);
            busyBinding.dispose();
        }
        BooleanBinding busy = currentStep.busyProperty().or(generating);
        busyBinding = busy;
        boolean lastStep = currentIndex.get() == stepTitleKeys.size() - 1;

        backButton.disableProperty().bind(busy.or(Bindings.createBooleanBinding(() -> currentIndex.get() == 0, currentIndex)));
        nextButton.disableProperty().bind(busy.or(currentStep.canProceedProperty().not()));
        nextButton.setVisible(!lastStep);
        nextButton.setManaged(!lastStep);
        generateButton.setVisible(lastStep);
        generateButton.setManaged(lastStep);
        generateButton.disableProperty().bind(busy);

        busy.addListener(busyListener);
    }

    /**
     * update the state (current, done, clickable) of the step buttons in the sidebar
     */
    private void updateStepButtons(){
        boolean busy = currentStep != null && (currentStep.busyProperty().get() || generating.get());
        for(int i = 0; i < stepButtons.size(); i++){
            Button button = stepButtons.get(i);
            button.pseudoClassStateChanged(CURRENT, i == currentIndex.get());
            button.pseudoClassStateChanged(DONE, i < currentIndex.get());
            // users can go back to previous steps; going forward is done using the next button
            button.setDisable(busy || i >= currentIndex.get() || i >= steps.size());
        }
    }

    /* ----------------------------------------------------------------------------------------------------------
     * actions
     * ---------------------------------------------------------------------------------------------------------- */

    /**
     * ask where to save the CRF(s) and generate them
     */
    private void generate(){
        EDC edc = RunSettings.getInstance().getEDC();
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(edc.getExtensionFilter());
        File file = fileChooser.showSaveDialog(stage);
        if(file == null){
            logger.log(Level.INFO, I18N.getLanguageText("mainCancelSave"));
            setStatus(I18N.getLanguageText("mainCancelSave"), null);
            return;
        }
        generateTo(file);
    }

    /**
     * generate the CRF(s) in the background, so the user interface stays responsive
     * @param file the file to write to
     */
    void generateTo(File file){
        EDC edc = RunSettings.getInstance().getEDC();
        generating.set(true);
        setStatus(I18N.getLanguageText("shellGenerating"), null);

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() {
                edc.generateCRFs(file);
                return null;
            }
        };
        task.setOnSucceeded(event -> {
            generating.set(false);
            logger.log(Level.INFO, I18N.getLanguageText("mainDone"));
            setStatus(I18N.getLanguageText("shellSaved") + " " + file.getName(), Styles.SUCCESS);
            // show where the CRF was saved, with buttons to open the folder or to start a new CRF
            if(currentStep instanceof SummaryPage summaryPage){
                summaryPage.showGenerated(file, this::startOver);
            }
        });
        task.setOnFailed(event -> {
            generating.set(false);
            Throwable exception = task.getException();
            logger.log(Level.ERROR, "A fatal error occurred:\n" + (exception != null ? exception.getMessage() : ""), exception);
            setStatus(I18N.getLanguageText("shellGenerateFailed"), Styles.DANGER);
            logToggle.setSelected(true);
        });

        Thread thread = new Thread(task, "crf-generation");
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * start a new CRF: back to the first step with nothing selected. Codebooks that were already retrieved are kept
     * in memory and in the cache, so they load quickly when used again
     */
    void startOver(){
        stage.getScene().setRoot(buildUi());
    }

    private void setStatus(String text, String styleClass){
        statusLabel.setText(text);
        statusLabel.getStyleClass().removeAll(Styles.SUCCESS, Styles.DANGER);
        statusLabel.setGraphic(null);
        if(styleClass != null){
            statusLabel.getStyleClass().add(styleClass);
            statusLabel.setGraphic(new FontIcon(Styles.SUCCESS.equals(styleClass) ? Material2AL.CHECK_CIRCLE : Material2AL.ERROR_OUTLINE));
        }
    }

    private void openSettings(){
        String localeBefore = I18N.getCurrentLocale();
        SettingsWindow.showSettings();
        // a different language: rebuild the interface. As before, this also resets the EDC selection
        if(!localeBefore.equals(I18N.getCurrentLocale())){
            stage.setTitle(I18N.getLanguageText("mainPageTitle"));
            stage.getScene().setRoot(buildUi());
        }
    }

    private void showHelp(){
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle(I18N.getLanguageText("mainHelpLink"));
        dialog.setHeaderText(null);

        Label helpText = new Label(I18N.getLanguageText("mainHelp"));
        helpText.setWrapText(true);
        helpText.setMaxWidth(640);
        ScrollPane scrollPane = new ScrollPane(helpText);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefViewportHeight(380);
        scrollPane.getStyleClass().add("plain-scroll");
        scrollPane.setPadding(new Insets(4));

        dialog.getDialogPane().setContent(scrollPane);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.getDialogPane().setPrefWidth(700);
        UiTheme.styleDialog(dialog);
        dialog.showAndWait();
    }
}
