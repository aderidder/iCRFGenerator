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

package icrfgenerator.gui.wizard.summarypage;

import atlantafx.base.controls.Card;
import atlantafx.base.theme.Styles;
import icrfgenerator.gui.i18n.I18N;
import icrfgenerator.gui.shell.WizardStep;
import icrfgenerator.settings.runsettings.RunSettings;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

public class SummaryPage extends WizardStep {

    public SummaryPage(){
        this.setHeaderText(I18N.getLanguageText("page4Title"));
    }

    /**
     * create the content of this page
     */
    private void buildPage(){
        RunSettings runSettings = RunSettings.getInstance();

        Label title = new Label(runSettings.getEDC().getEDCName());
        title.getStyleClass().add(Styles.TITLE_3);

        Label summary = new Label(runSettings.getSummary());
        summary.setWrapText(true);
        summary.getStyleClass().add("summary-text");

        Card card = new Card();
        card.setHeader(title);
        card.setBody(summary);
        card.setMaxWidth(760);

        VBox vBox = new VBox(16, card);
        ScrollPane scrollPane = new ScrollPane(vBox);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("plain-scroll");
        this.setContent(scrollPane);
    }

    /**
     * things to do when we enter the page
     */
    @Override
    public void onEnter() {
        buildPage();
    }
}
