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

import atlantafx.base.controls.Message;
import atlantafx.base.theme.Styles;
import icrfgenerator.gui.i18n.I18N;
import icrfgenerator.settings.GlobalSettings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Insets;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.material2.Material2AL;

import java.util.Map;
import java.util.function.Consumer;

/**
 * First step: select the EDC (format) for which the CRF(s) will be generated
 */
class EdcStep extends WizardStep {
    // i18n keys with a short description per EDC
    private static final Map<String, String> edcDescriptionKeys = Map.of(
            "REDCap", "edcInfoREDCap",
            "LibreClinica / OpenClinica 3", "edcInfoOC3",
            "Castor - Step", "edcInfoCastorStep",
            "Castor - Report", "edcInfoCastorReport",
            "Castor - Survey", "edcInfoCastorSurvey",
            "ODM-XML", "edcInfoODM",
            "Molgenis EMX", "edcInfoEMX"
    );

    private final BooleanProperty noEdcSelected = new SimpleBooleanProperty(true);
    private final ToggleGroup toggleGroup = new ToggleGroup();

    /**
     * @param onEdcSelected called with the name of the EDC when the user selects one
     */
    EdcStep(Consumer<String> onEdcSelected){
        bindMayNotProceed(noEdcSelected);
        setHeaderText(I18N.getLanguageText("edcStepHeader"));

        Message welcome = new Message(I18N.getLanguageText("edcStepWelcomeTitle"), I18N.getLanguageText("edcStepWelcome"), new FontIcon(Material2AL.INFO));
        welcome.getStyleClass().add(Styles.ACCENT);

        TilePane cards = new TilePane();
        cards.setHgap(12);
        cards.setVgap(12);
        cards.setPrefTileWidth(270);
        // a fixed tile height: wrapped labels would otherwise make the tiles very tall
        cards.setPrefTileHeight(118);
        cards.setPrefColumns(3);

        for(String edc : GlobalSettings.getEdcList()){
            cards.getChildren().add(createCard(edc, onEdcSelected));
        }

        VBox vBox = new VBox(20, welcome, cards);
        vBox.setPadding(new Insets(0, 4, 4, 0));

        ScrollPane scrollPane = new ScrollPane(vBox);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("plain-scroll");
        setContent(scrollPane);
    }

    /**
     * create a selectable card for an EDC
     * @param edc           name of the EDC
     * @param onEdcSelected called when the card is selected
     * @return the card
     */
    private ToggleButton createCard(String edc, Consumer<String> onEdcSelected){
        Label title = new Label(edc);
        title.getStyleClass().add(Styles.TITLE_4);

        Label description = new Label(I18N.getLanguageText(edcDescriptionKeys.getOrDefault(edc, "edcInfoDefault")));
        description.setWrapText(true);
        description.getStyleClass().add(Styles.TEXT_MUTED);

        VBox body = new VBox(6, title, description);

        ToggleButton card = new ToggleButton();
        card.setGraphic(body);
        card.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        card.getStyleClass().add("edc-card");
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMaxHeight(Double.MAX_VALUE);
        card.setToggleGroup(toggleGroup);
        card.setId(edc);

        // an EDC can't be deselected by clicking it again; another EDC has to be chosen instead
        card.addEventFilter(MouseEvent.MOUSE_RELEASED, event -> {
            if(card.isSelected()){
                event.consume();
            }
        });
        card.setOnAction(event -> {
            if(card.isSelected()){
                noEdcSelected.set(false);
                onEdcSelected.accept(edc);
            }
        });
        return card;
    }
}
