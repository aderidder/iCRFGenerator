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

import javafx.beans.property.*;
import javafx.beans.value.ObservableBooleanValue;
import javafx.scene.Node;

/**
 * A step of the wizard shown in the main window (see {@link AppShell}).
 * Replaces ControlsFX' WizardPane: a step provides content and a header text, tells whether the user may proceed
 * and whether it is busy (e.g. loading codebooks), during which navigation is disabled.
 */
public abstract class WizardStep {
    private final ObjectProperty<Node> content = new SimpleObjectProperty<>();
    private final StringProperty headerText = new SimpleStringProperty("");
    private final BooleanProperty busy = new SimpleBooleanProperty(false);
    private final BooleanProperty canProceed = new SimpleBooleanProperty(true);

    /**
     * called when the step becomes the current step
     */
    public void onEnter(){
    }

    /**
     * called when the user leaves the step (both forward and backward)
     */
    public void onExit(){
    }

    /**
     * set the step's content
     * @param node the content
     */
    protected void setContent(Node node){
        content.set(node);
    }

    /**
     * set the text shown above the step's content
     * @param text the text
     */
    protected void setHeaderText(String text){
        headerText.set(text);
    }

    /**
     * while busy, the navigation is disabled
     * @param busy whether the step is busy
     */
    protected void setBusy(boolean busy){
        this.busy.set(busy);
    }

    /**
     * the user may proceed to the next step if mayNotProceed is false
     * @param mayNotProceed property that is true while the user may not proceed
     */
    protected void bindMayNotProceed(ObservableBooleanValue mayNotProceed){
        canProceed.bind(javafx.beans.binding.Bindings.not(mayNotProceed));
    }

    ReadOnlyObjectProperty<Node> contentProperty(){
        return content;
    }

    ReadOnlyStringProperty headerTextProperty(){
        return headerText;
    }

    ReadOnlyBooleanProperty busyProperty(){
        return busy;
    }

    ReadOnlyBooleanProperty canProceedProperty(){
        return canProceed;
    }
}
