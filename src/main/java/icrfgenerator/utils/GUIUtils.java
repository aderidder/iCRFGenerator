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

package icrfgenerator.utils;

import atlantafx.base.controls.Message;
import atlantafx.base.theme.Styles;
import icrfgenerator.resourcemanagement.ResourceManager;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import org.controlsfx.control.CheckComboBox;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.material2.Material2AL;
import org.kordamp.ikonli.material2.Material2MZ;
import icrfgenerator.gui.i18n.I18N;
import javafx.scene.control.Button;

import java.util.List;

public class GUIUtils {

    /**
     * create a standard gridpane
     * @return gridpane
     */
    public static GridPane createGridPane(){
        GridPane gridPane = new GridPane();
        gridPane.setVgap(5);
        gridPane.setHgap(15);
        return gridPane;
    }

    /**
     * create a standard combobox
     * @param id id of the combobox
     * @param itemList content of the combobox
     * @return a new combobox
     */
    public static ComboBox<String> createComboBox(String id, List<String> itemList) {
        ComboBox<String> comboBox = new ComboBox<>(FXCollections.observableList(itemList));
        comboBox.setId(id);
        return comboBox;
    }

    /**
     * create a standard checkcombobox
     * @param stringList list of items
     * @return new checkcombobox
     */
    public static CheckComboBox<String> createCheckComboBox(List<String> stringList){
        CheckComboBox<String> checkComboBox = new CheckComboBox<>(FXCollections.observableList(stringList));
        checkComboBox.setDisable(true);
        return checkComboBox;
    }

    public static Label createWrappedLabel(String labelText, int prefWidth){
        Label label = new Label(labelText);
        label.setWrapText(true);
        label.setPrefWidth(prefWidth);
        return label;
    }

    public static Text createWrappedText(String labelText, int prefWidth){
        Text label = new Text(labelText);
        label.setWrappingWidth(prefWidth);
        return label;
    }

    /**
     * add tooltip to an item
     * @param control item to which to add the tooltip
     * @param helpText the text to show in the tooltip
     */
    public static void addTooltip(Control control, String helpText){
        Tooltip tooltip = new Tooltip(helpText);
        control.setTooltip(tooltip);
    }

    /**
     * create a pane with a loading icon and a message
     * @param message the message to show
     * @return the pane
     */
    public static Node createLoadingPane(String message){
        return createLoadingPane(message, List.of(), null);
    }

    /**
     * create a loading card: a spinner, a title, the codebooks that are being retrieved (with their source)
     * and optionally a hint
     * @param title         what is being done, e.g. "Retrieving the codebooks"
     * @param codebookNames the codebooks being retrieved
     * @param hint          an extra explanation, or null
     * @return the pane
     */
    public static Node createLoadingPane(String title, List<String> codebookNames, String hint){
        ProgressIndicator progressIndicator = new ProgressIndicator();
        progressIndicator.setPrefSize(44, 44);
        progressIndicator.setMinSize(44, 44);

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add(Styles.TITLE_4);
        titleLabel.setWrapText(true);

        HBox header = new HBox(16, progressIndicator, titleLabel);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(14, header);
        card.getStyleClass().add("loading-card");
        card.setMaxWidth(560);
        card.setFillWidth(true);

        // the codebooks that are being retrieved, with their source
        if(!codebookNames.isEmpty()){
            VBox codebooks = new VBox(6);
            for(String codebookName : codebookNames){
                Label name = new Label(codebookName);
                name.setMinWidth(0);
                HBox row = new HBox(10, name, new atlantafx.base.controls.Spacer(), createSourceBadge(codebookName));
                row.setAlignment(Pos.CENTER_LEFT);
                codebooks.getChildren().add(row);
            }
            codebooks.getStyleClass().add("loading-codebooks");
            card.getChildren().add(codebooks);
        }

        if(hint != null && !hint.isBlank()){
            Label hintLabel = new Label(hint);
            hintLabel.setWrapText(true);
            hintLabel.getStyleClass().addAll(Styles.TEXT_MUTED, Styles.TEXT_SMALL);
            card.getChildren().add(hintLabel);
        }

        // the card is shown in the upper part of the page, which looks more balanced than the exact centre
        VBox outer = new VBox(card);
        outer.setAlignment(Pos.TOP_CENTER);
        outer.getStyleClass().add("loading-pane");
        return outer;
    }

    /**
     * create a badge showing a codebook's source (e.g. ART-DECOR, openEHR)
     * @param codebookName name of the codebook
     * @return the badge
     */
    public static Label createSourceBadge(String codebookName){
        String source = icrfgenerator.settings.GlobalSettings.getSource(codebookName);
        Label badge = new Label(source);
        badge.getStyleClass().addAll("source-badge", "source-" + source.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]", ""));
        badge.setMinWidth(Region.USE_PREF_SIZE);
        return badge;
    }

    /**
     * whether any of the codebooks comes from ART-DECOR
     * @param codebookNames the codebooks
     * @return true if at least one is an ART-DECOR codebook
     */
    public static boolean anyFromArtDecor(List<String> codebookNames){
        return codebookNames.stream().anyMatch(name ->
                icrfgenerator.settings.GlobalSettings.getSource(name).toUpperCase(java.util.Locale.ROOT).replaceAll("[^A-Z]", "").equals("ARTDECOR"));
    }

    /**
     * create a pane explaining why retrieving a codebook failed: which codebook and source, what went wrong,
     * what the user can do about it and the technical details, plus a button to try again
     * @param throwable   the problem
     * @param fallbackKey i18n key of a general message, used when nothing specific is known
     * @param retry       called when the user presses "try again"
     * @return the pane
     */
    public static Node createRetrievalErrorPane(Throwable throwable, String fallbackKey, Runnable retry){
        if(throwable == null){
            return createErrorPane(I18N.getLanguageText(fallbackKey));
        }
        RetrievalProblem problem = RetrievalProblem.of(throwable);
        String typeKey = switch (problem.getType()) {
            case SERVER_ERROR -> "retrievalServerError";
            case NOT_FOUND -> "retrievalNotFound";
            case REQUEST_REFUSED -> "retrievalRefused";
            case TIMEOUT -> "retrievalTimeout";
            case NO_CONNECTION -> "retrievalNoConnection";
            case SECURE_CONNECTION -> "retrievalSecureConnection";
            case INVALID_DATA -> "retrievalInvalidData";
            case OTHER -> "retrievalOther";
        };

        String title = problem.getCodebookName().isEmpty()
                ? I18N.getLanguageText("retrievalTitleGeneric")
                : fill(I18N.getLanguageText("retrievalTitle"), problem);
        Message message = new Message(title, fill(I18N.getLanguageText(typeKey), problem), new FontIcon(Material2AL.ERROR_OUTLINE));
        message.getStyleClass().add(Styles.DANGER);

        Label hint = new Label(fill(I18N.getLanguageText(typeKey + "Hint"), problem), new FontIcon(Material2AL.LIGHTBULB));
        hint.setWrapText(true);
        hint.getStyleClass().add("retrieval-hint");

        String details = I18N.getLanguageText("retrievalDetails") + " " + problem.getTechnicalDetails();
        Label detailsLabel = new Label(details);
        detailsLabel.setWrapText(true);
        detailsLabel.getStyleClass().addAll(Styles.TEXT_MUTED, Styles.TEXT_SMALL);

        Button retryButton = new Button(I18N.getLanguageText("retrievalRetry"), new FontIcon(Material2MZ.REFRESH));
        retryButton.getStyleClass().add(Styles.ACCENT);
        retryButton.setOnAction(event -> retry.run());

        VBox vBox = new VBox(12, message, hint, detailsLabel, retryButton);
        vBox.setMaxWidth(760);
        vBox.setAlignment(Pos.TOP_LEFT);
        VBox outer = new VBox(vBox);
        outer.setAlignment(Pos.TOP_LEFT);
        return outer;
    }

    /**
     * fill in the placeholders of a retrieval error text
     * @param text    the text with placeholders
     * @param problem the problem
     * @return the text
     */
    private static String fill(String text, RetrievalProblem problem){
        String source = switch (problem.getSource().toUpperCase().replaceAll("[^A-Z]", "")) {
            case "ARTDECOR" -> "ART-DECOR";
            case "OPENEHR" -> "openEHR";
            default -> problem.getSource().isEmpty() ? I18N.getLanguageText("retrievalTheServer") : problem.getSource();
        };
        String host = problem.getServerHost().isEmpty() ? source : problem.getServerHost();
        return text.replace("{codebook}", problem.getCodebookName())
                .replace("{source}", source)
                .replace("{host}", host)
                .replace("{status}", Integer.toString(problem.getHttpStatus()))
                .replace("{timeout}", Integer.toString(icrfgenerator.settings.GlobalSettings.getCodebookReadTimeout() / 1000));
    }

    /**
     * create a pane with an error message
     * @param message the message to show
     * @return the pane
     */
    public static Node createErrorPane(String message){
        Message errorMessage = new Message(null, message, new FontIcon(Material2AL.ERROR_OUTLINE));
        errorMessage.getStyleClass().add(Styles.DANGER);
        errorMessage.setMaxWidth(760);

        VBox vBox = new VBox(errorMessage);
        vBox.setAlignment(Pos.TOP_LEFT);
        return vBox;
    }


    /**
     * helper for creating an imageview
     * @param height heigth
     * @param width width
     * @param image string name of the image
     * @return imageview
     */
    public static ImageView getImageView(int height, int width, String image){
        ImageView imageView = new ImageView();
        imageView.setFitHeight(height);
        imageView.setFitWidth(width);
        imageView.setImage(ResourceManager.getResourceImage(image));
        return imageView;
    }
}
