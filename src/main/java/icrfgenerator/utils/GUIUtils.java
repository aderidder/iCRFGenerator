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
        ProgressIndicator progressIndicator = new ProgressIndicator();
        progressIndicator.setPrefSize(56, 56);

        Label label = new Label(message);
        label.setWrapText(true);
        label.setMaxWidth(520);
        label.setTextAlignment(TextAlignment.CENTER);
        label.getStyleClass().add(Styles.TEXT_MUTED);

        VBox vBox = new VBox(18, progressIndicator, label);
        vBox.setAlignment(Pos.CENTER);
        vBox.getStyleClass().add("loading-pane");
        return vBox;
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
