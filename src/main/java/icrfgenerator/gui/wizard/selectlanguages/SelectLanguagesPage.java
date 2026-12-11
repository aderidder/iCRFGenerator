package icrfgenerator.gui.wizard.selectlanguages;

import atlantafx.base.controls.Card;
import atlantafx.base.theme.Styles;
import icrfgenerator.gui.i18n.I18N;
import icrfgenerator.gui.shell.WizardStep;
import icrfgenerator.settings.runsettings.RunSettings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.util.*;

/**
 * select languages page
 */
public class SelectLanguagesPage extends WizardStep {
    // boolean property which we use to check whether we can proceed to the next page
    private static final BooleanProperty mayNotProceed = new SimpleBooleanProperty();

    private static RunSettings runSettings = RunSettings.getInstance();

    public SelectLanguagesPage(){
        bindMayNotProceed(mayNotProceed);
        this.setHeaderText(I18N.getLanguageText("pageSelectLanguagesTitle"));
    }

    /**
     * reset things
     */
    public static void reset(){
        runSettings = RunSettings.getInstance();
    }

    private void buildPage(){
        createContent();
    }

    /**
     * create the content of this page
     */
    private void createContent(){
        Node mainLanguage = createMainLanguageSelector();
        Node otherLanguages = createOtherLanguagesSelector();
        HBox.setHgrow(mainLanguage, Priority.ALWAYS);
        HBox.setHgrow(otherLanguages, Priority.ALWAYS);
        HBox hBox = new HBox(16, mainLanguage, otherLanguages);
        hBox.setAlignment(Pos.TOP_LEFT);

        ScrollPane scrollPane = new ScrollPane(hBox);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("plain-scroll");
        // set the content
        this.setContent(scrollPane);
        checkMayProceed();
    }

    /**
     * create a card with a title, a short explanation and the given content
     * @param titleKey       i18n key of the title
     * @param descriptionKey i18n key of the explanation
     * @param content        the content
     * @return the card
     */
    private Card createCard(String titleKey, String descriptionKey, Node content){
        Label title = new Label(I18N.getLanguageText(titleKey));
        title.getStyleClass().add(Styles.TITLE_4);
        Label description = new Label(I18N.getLanguageText(descriptionKey));
        description.getStyleClass().add(Styles.TEXT_MUTED);
        description.setWrapText(true);

        Card card = new Card();
        card.setHeader(title);
        card.setSubHeader(description);
        card.setBody(content);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMinWidth(260);
        return card;
    }

    /**
     * creates the part that allows a user to select the main language
     * @return a card with radiobuttons
     */
    private Node createMainLanguageSelector(){
        final ToggleGroup group = new ToggleGroup();
        final VBox vBox = new VBox();

        String curMainLanguage = runSettings.getMainSimpleLanguage();

        // the overlapping languages are based on the simple language names
        // however, we want the UI to show the descriptive names
        // fetch a (tree)map which uses descriptive --> simple and iterate the entries
        Map<String, String> overlappingDescriptiveToSimpleLangaugeMap = runSettings.getOverlappingDescriptiveToSimpleLanguageMap();

        for(Map.Entry<String, String> languageEntry:overlappingDescriptiveToSimpleLangaugeMap.entrySet()){
            String descriptiveName = languageEntry.getKey();
            String simpleName = languageEntry.getValue();
            RadioButton radioButton = new RadioButton(descriptiveName);
            radioButton.setId(simpleName);
            radioButton.setToggleGroup(group);
            if(simpleName.equalsIgnoreCase(curMainLanguage)){
                radioButton.setSelected(true);
            }
            radioButton.setOnAction(event->updateMainLanguage(radioButton));
            vBox.getChildren().add(radioButton);
        }

        if(group.getSelectedToggle()==null){
            runSettings.setMainSimpleLanguage("");
        }

        vBox.setSpacing(8);
        return createCard("pageSelectLanguagesMainLanguage", "pageSelectLanguagesMainLanguageInfo", vBox);
    }

    /**
     * when the main language is changed, inform the runsettings and check whether the user
     * may proceed to the next page
     * @param radioButton the radiobutton that fired the event
     */
    private void updateMainLanguage(RadioButton radioButton){
        runSettings.setMainSimpleLanguage(radioButton.getId());
        checkMayProceed();
    }

    /**
     * creates the part that allows a user to select the other languages
     * @return gridpane with checkboxes
     */
    private Node createOtherLanguagesSelector(){
        final VBox vBox = new VBox();

        List<String> curOtherLanguages = runSettings.getOtherSimpleLanguages();
        List<String> newOtherLanguages = new ArrayList<>();

        // the overlapping languages are based on the simple language names
        // however, we want the UI to show the descriptive names
        // fetch a (tree)map which uses descriptive --> simple and iterate the entries
        Map<String, String> overlappingDescriptiveToSimpleLanguageMap = runSettings.getOverlappingDescriptiveToSimpleLanguageMap();

        for(Map.Entry<String, String> languageEntry:overlappingDescriptiveToSimpleLanguageMap.entrySet()) {
            String descriptiveName = languageEntry.getKey();
            String simpleName = languageEntry.getValue();
            CheckBox checkBox = new CheckBox(descriptiveName);
            checkBox.setId(simpleName);

            if(curOtherLanguages.contains(simpleName)){
                newOtherLanguages.add(simpleName);
                checkBox.setSelected(true);
            }
            checkBox.setOnAction(event->updateOtherLanguage(checkBox));
            vBox.getChildren().add(checkBox);
        }

        runSettings.setOtherSimpleLanguage(newOtherLanguages);

        vBox.setSpacing(8);
        return createCard("pageSelectLanguagesOtherLanguages", "pageSelectLanguagesOtherLanguagesInfo", vBox);
    }

    /**
     * when a checkbox is changed, update the runsettings
     * @param checkBox the checkbox which fired the event
     */
    private void updateOtherLanguage(CheckBox checkBox){
        if(checkBox.isSelected()){
            runSettings.addOtherSimpleLanguage(checkBox.getId());
        }
        else{
            runSettings.removeOtherSimpleLanguage(checkBox.getId());
        }
    }

    /**
     * check whether a user may proceed to the next page
     * this is based on whether there is at least one selected codebook
     */
    private void checkMayProceed(){
        mayNotProceed.setValue(runSettings.getMainSimpleLanguage().equalsIgnoreCase(""));
    }


    /**
     * things to do when we enter the page
     */
    @Override
    public void onEnter() {
        buildPage();
    }
}
