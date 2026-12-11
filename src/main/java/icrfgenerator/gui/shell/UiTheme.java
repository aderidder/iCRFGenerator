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

import atlantafx.base.theme.PrimerDark;
import atlantafx.base.theme.PrimerLight;
import icrfgenerator.resourcemanagement.ResourceManager;
import javafx.application.Application;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.control.Dialog;
import javafx.stage.Window;

import java.util.prefs.Preferences;

/**
 * Applies the application theme: AtlantaFX' Primer theme (light or dark) plus our own app.css.
 * The light/dark choice is remembered between runs.
 */
public final class UiTheme {
    private static final String PREF_DARK = "darkTheme";
    private static final Preferences preferences = Preferences.userNodeForPackage(UiTheme.class);
    private static final BooleanProperty dark = new SimpleBooleanProperty(false);
    private static Window mainWindow;

    private UiTheme(){
    }

    /**
     * apply the theme that was used last time; call this once at startup
     */
    public static void init(){
        boolean darkTheme = false;
        try {
            darkTheme = preferences.getBoolean(PREF_DARK, false);
        } catch (Exception ignored) {
            // preferences unavailable: use the default
        }
        setDark(darkTheme);
    }

    /**
     * switch between the light and dark theme
     * @param darkTheme true for the dark theme
     */
    public static void setDark(boolean darkTheme){
        dark.set(darkTheme);
        Application.setUserAgentStylesheet(darkTheme ? new PrimerDark().getUserAgentStylesheet() : new PrimerLight().getUserAgentStylesheet());
        try {
            preferences.putBoolean(PREF_DARK, darkTheme);
        } catch (Exception ignored) {
            // preferences unavailable: the choice is just not remembered
        }
    }

    public static BooleanProperty darkProperty(){
        return dark;
    }

    /**
     * the url of our own stylesheet, which is added on top of the AtlantaFX theme
     * @return the stylesheet url
     */
    public static String appStylesheet(){
        return ResourceManager.getResourceStyleSheet("app.css");
    }

    static void setMainWindow(Window window){
        mainWindow = window;
    }

    /**
     * give a dialog the application's look and let it belong to the main window
     * @param dialog the dialog
     */
    public static void styleDialog(Dialog<?> dialog){
        dialog.getDialogPane().getStylesheets().add(appStylesheet());
        dialog.getDialogPane().getStyleClass().add("app-dialog");
        if(mainWindow != null && dialog.getOwner() == null){
            dialog.initOwner(mainWindow);
        }
    }
}
