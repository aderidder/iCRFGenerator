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
import atlantafx.base.controls.Message;
import atlantafx.base.theme.Styles;
import icrfgenerator.gui.i18n.I18N;
import icrfgenerator.gui.shell.WizardStep;
import icrfgenerator.settings.runsettings.RunSettings;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.apache.logging.log4j.LogManager;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.material2.Material2AL;

import java.awt.Desktop;
import java.io.File;

public class SummaryPage extends WizardStep {
    private final VBox content = new VBox(16);
    private Node generatedCard;

    public SummaryPage(){
        this.setHeaderText(I18N.getLanguageText("page4Title"));
        content.setPadding(new javafx.geometry.Insets(2, 0, 2, 0));
    }

    /**
     * show that the CRF(s) were generated: where they were saved, and buttons to open the folder or start a new CRF
     * @param file       the file the user chose (some EDCs add e.g. the language to the file name)
     * @param startOver  called when the user wants to start a new CRF
     */
    public void showGenerated(File file, Runnable startOver){
        File folder = file.getAbsoluteFile().getParentFile();

        Button openFolderButton = new Button(I18N.getLanguageText("generatedOpenFolder"), new FontIcon(Material2AL.FOLDER_OPEN));
        openFolderButton.setOnAction(event -> openFolder(folder));
        Button startOverButton = new Button(I18N.getLanguageText("generatedStartOver"), new FontIcon(Material2AL.ADD));
        startOverButton.getStyleClass().add(Styles.ACCENT);
        startOverButton.setOnAction(event -> startOver.run());
        // the CRF has been saved, so closing the program is a natural next step
        Button exitButton = new Button(I18N.getLanguageText("generatedExit"), new FontIcon(Material2AL.EXIT_TO_APP));
        exitButton.getStyleClass().add(Styles.FLAT);
        exitButton.setOnAction(event -> {
            javafx.application.Platform.exit();
            System.exit(0);
        });
        HBox buttons = new HBox(8, openFolderButton, startOverButton, exitButton);

        Label tip = new Label(I18N.getLanguageText("generatedTip"));
        tip.setWrapText(true);
        tip.getStyleClass().addAll(Styles.TEXT_MUTED, Styles.TEXT_SMALL);

        Message message = new Message(I18N.getLanguageText("generatedTitle"),
                I18N.getLanguageText("generatedDescription").replace("{folder}", folder.getPath()).replace("{file}", file.getName()),
                new FontIcon(Material2AL.CHECK_CIRCLE));
        message.getStyleClass().add(Styles.SUCCESS);

        VBox card = new VBox(10, message, buttons, tip);

        // shown below the summary
        if(generatedCard != null){
            content.getChildren().remove(generatedCard);
        }
        generatedCard = card;
        content.getChildren().add(card);
    }

    /**
     * open a folder in the file explorer (Windows Explorer, Finder). Done in the background, as this can take a moment
     * @param folder the folder
     */
    private static void openFolder(File folder){
        Thread thread = new Thread(() -> {
            try {
                Desktop.getDesktop().open(folder);
            } catch (Exception e) {
                LogManager.getLogger(SummaryPage.class).error("Could not open the folder " + folder + ": " + e.getMessage());
            }
        }, "open-folder");
        thread.setDaemon(true);
        thread.start();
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

        generatedCard = null;
        content.getChildren().setAll(card);
        ScrollPane scrollPane = new ScrollPane(content);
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
