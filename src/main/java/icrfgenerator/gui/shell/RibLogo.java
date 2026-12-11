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

import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/**
 * The Registry in a Box logo as vectors: the box symbol (the paths of images/rib_logo.svg) and the name as text.
 * Unlike the png, it stays sharp at small sizes and has a transparent background.
 * The colours are set in app.css (.rib-logo ...).
 */
class RibLogo extends HBox {
    // the paths of images/rib_logo.svg, in the coordinates of the original 1133x1133 logo
    private static final String[] SYMBOL_PATHS = {
            "M477,329 V208 H607 L666,268 V329",                       // document
            "M603,208 V269 H666",                                     // folded corner
            "M441,329 H702 V590 H441 Z",                              // box
            "M441,329 L383,416",                                      // left flap
            "M702,329 L760,416"                                       // right flap
    };
    // the handle is drawn with a thinner line
    private static final String HANDLE_PATH = "M533,391 H611 A20,20 0 0 1 611,431 H533 A20,20 0 0 1 533,391 Z";
    // height of the symbol in the original coordinates (including the stroke)
    private static final double SYMBOL_HEIGHT = 430;

    /**
     * @param height height of the symbol in pixels
     */
    RibLogo(double height){
        getStyleClass().add("rib-logo");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(8);

        Group symbolPaths = new Group();
        for(String path : SYMBOL_PATHS){
            symbolPaths.getChildren().add(createPath(path, 24));
        }
        symbolPaths.getChildren().add(createPath(HANDLE_PATH, 16));
        double scale = height / SYMBOL_HEIGHT;
        symbolPaths.setScaleX(scale);
        symbolPaths.setScaleY(scale);
        // a Group takes transforms of its children into account for its layout bounds, so the scaled symbol
        // gets its actual (scaled) size in the HBox
        Group symbol = new Group(symbolPaths);

        Label registry = new Label("REGISTRY");
        Label inABox = new Label("IN A BOX");
        registry.getStyleClass().add("rib-logo-text");
        inABox.getStyleClass().add("rib-logo-text");
        VBox name = new VBox(-3, registry, inABox);
        name.setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(symbol, name);
    }

    /**
     * create one line of the symbol
     * @param path        the svg path
     * @param strokeWidth the line width (in the original coordinates)
     * @return the shape
     */
    private static SVGPath createPath(String path, double strokeWidth){
        SVGPath svgPath = new SVGPath();
        svgPath.setContent(path);
        svgPath.getStyleClass().add("rib-logo-shape");
        svgPath.setStrokeWidth(strokeWidth);
        svgPath.setStrokeLineJoin(StrokeLineJoin.MITER);
        svgPath.setStrokeLineCap(StrokeLineCap.BUTT);
        return svgPath;
    }
}
