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

package icrfgenerator.gui;

import atlantafx.base.theme.Styles;
import icrfgenerator.gui.i18n.I18N;
import icrfgenerator.gui.shell.UiTheme;
import icrfgenerator.utils.GUIUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;

/**
 * dialog for the "About"
 */
public class AboutWindow extends Dialog<ButtonType>{

    private static final double prefWidth = 720;
    private static final double prefHeight = 560;

    public static void showAbout(){
        AboutWindow aboutWindow = new AboutWindow();
        aboutWindow.showAndWait();
    }

    private AboutWindow(){
        createDialog();
    }

    /**
     * create the dialog
     */
    private void createDialog(){
        setTitle(I18N.getLanguageText("aboutPageTitle"));
        getDialogPane().setPrefSize(prefWidth, prefHeight);
        setResizable(true);
        UiTheme.styleDialog(this);

        // add an ok button
        getDialogPane().getButtonTypes().addAll(ButtonType.OK);

        // generate the panes
        Node topPane = setupTopPane();
        Node centerPane = setupCenterPane();
        Node bottomPane = setupBottomPane();

        // add them to the borderpane
        BorderPane borderPane = new BorderPane();
        borderPane.setTop(topPane);
        borderPane.setCenter(centerPane);
        borderPane.setBottom(bottomPane);

        // set the content of the dialog
        getDialogPane().setContent(borderPane);
    }


    /**
     * create the toppane
     * @return the toppane
     */
    private Node setupTopPane(){
        Label sceneTitle = new Label(I18N.getLanguageText("aboutTitle"));
        sceneTitle.getStyleClass().add(Styles.TITLE_3);
        sceneTitle.setPadding(new Insets(0,0,10,0));
        return sceneTitle;
    }

    /**
     * create the centerpane
     * @return the centerpane
     */
    private Node setupCenterPane(){
        TextArea textArea = new TextArea(I18N.getLanguageText("aboutText"));
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.getStyleClass().add("about-text");
        return textArea;
    }

    /**
     * create a grid with logos
     * @return a node with the bottom pane's content
     */
    private Node setupBottomPane(){
        double f=0.70;
        int height=(int) Math.floor(60*f);
        int width= (int) Math.floor(70*f);

        GridPane grid = new GridPane();
        grid.setHgap(55);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER);
        grid.setPadding(new Insets(10,0,0,0));

        // first row
        ImageView vumcImv = GUIUtils.getImageView(height,2*width,"vumc_white.png");
        grid.add(vumcImv,0,0,2,1);

        ImageView antonieImv = GUIUtils.getImageView(height,2*width,"nki_white.png");
        grid.add(antonieImv,2,0,2,1);

        ImageView lygatureImv = GUIUtils.getImageView(height,2*width,"lygature_white.png");
        grid.add(lygatureImv,4,0,2,1);

        ImageView kwfImv = GUIUtils.getImageView(height,2*width,"kwf_white.png");
        grid.add(kwfImv,6,0,2,1);

        // second row...
        ImageView nictizImv = GUIUtils.getImageView(height,2*width,"nictiz_white.png");
        grid.add(nictizImv,0,1,2,1);

        ImageView aumcImv = GUIUtils.getImageView(height,5*width,"aumc_white.png");
        grid.add(aumcImv,2,1,5,1);

//        ImageView bbmriImv = GUIUtils.getImageView(height,2*width,"bbmri_white.png");
        ImageView bbmriImv = GUIUtils.getImageView(2*height,width,"nwo.png");
        grid.add(bbmriImv,6,1,2,2);

        // third row
        ImageView amcImv = GUIUtils.getImageView(height,2*width,"amc_white.png");
        grid.add(amcImv,0,2,2,1);

        ImageView healthriImv = GUIUtils.getImageView(height,3*width,"healthri_white_small.png");
        grid.add(healthriImv,2,2,3,1);


        // the logos have white backgrounds, so they are shown on a white card (also in the dark theme)
        grid.setId("icons");
        grid.getStyleClass().add("logo-card");
        BorderPane.setMargin(grid, new Insets(12, 0, 0, 0));
        return grid;
    }

}
