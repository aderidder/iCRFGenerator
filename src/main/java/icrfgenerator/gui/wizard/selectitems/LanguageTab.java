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

package icrfgenerator.gui.wizard.selectitems;

import icrfgenerator.codebook.CodebookItem;
import icrfgenerator.codebook.CodebookManager;
//import icrfgenerator.codebook.artdecor.CodebookItem;
import icrfgenerator.codebook.shared.CodebookStructureNode;
import icrfgenerator.types.NodeType;
import icrfgenerator.edc.edc.edcspecificpane.EDCSpecificPane;
import atlantafx.base.controls.CustomTextField;
import atlantafx.base.controls.Spacer;
import atlantafx.base.theme.Styles;
import icrfgenerator.gui.i18n.I18N;
import icrfgenerator.settings.runsettings.RunSettings;
import icrfgenerator.utils.KeyUtils;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.BooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableSet;
import javafx.css.PseudoClass;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.controlsfx.control.CheckTreeView;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.material2.Material2AL;
import org.kordamp.ikonli.material2.Material2MZ;

import java.util.HashSet;
import java.util.Set;

/**
 * class which represents a tab for a single codebook language
 */
class LanguageTab extends Tab{
    private final String key;
    private final SelectItemsPage selectItemsPage;
    private final StateTracker stateTracker = new StateTracker();
    private final ObservableSet<CheckBoxTreeItem<CodebookItem>> searchMatches = FXCollections.observableSet(new HashSet<>());

    /**
     * constructor for a new language tab
     * @param codebook  name of the codebook
     * @param datasetId id of the codebook dataset
     * @param simpleLanguage  language of the codebook
     * @param selectItemsPage     reference to the page
     */
    LanguageTab(String codebook, String datasetId, String simpleLanguage, SelectItemsPage selectItemsPage, String title){
        super(title);
        this.selectItemsPage = selectItemsPage;
        key = KeyUtils.getSimpleLanguageKey(codebook, datasetId, simpleLanguage);
        setId(key);
        setClosable(false);
        setupLanguageTabContent();
    }

    /**
     * update the Properties Dialog to show the properties of the item available in the StateTracker
     * this ensures that the Properties Dialog's content properly updates when selecting:
     * - a different codebook
     * - a different language
     * - a different item
     */
    void updatePropertiesDialogWindow(){
        CodebookItem codebookItem = stateTracker.getStateCodebookItem();
        if(codebookItem!=null) {
            PropertiesDialog.updateWindow(codebookItem);
        }
    }

    /**
     * create the tab's content
     */
    private void setupLanguageTabContent(){
        // get the EDC-specific pane, which is shown on the right side
        EDCSpecificPane edcSpecificPane = RunSettings.getInstance().getEDC().generateRightSidePane();
        Pane rightSidePane = edcSpecificPane.getPane();
        rightSidePane.getStyleClass().add("edc-pane");
        ScrollPane rightScrollPane = new ScrollPane(rightSidePane);
        rightScrollPane.setFitToWidth(true);
        rightScrollPane.setFitToHeight(true);
        rightScrollPane.getStyleClass().add("plain-scroll");

        // generate the leftside pane (basically the tree and search functionality)
        Pane leftSidePane = generateLeftSidePane(edcSpecificPane);
        leftSidePane.setMinWidth(220);

        // a split pane allows the user to resize both sides
        SplitPane splitPane = new SplitPane(leftSidePane, rightScrollPane);
        splitPane.setDividerPositions(0.34);
        SplitPane.setResizableWithParent(leftSidePane, false);
        splitPane.getStyleClass().add("items-split");

        // add the split pane to the language tab
        setContent(splitPane);
    }

    /**
     * create the content for the left side of the borderpane
     * this consists of the tree and the search functionality for the tree
     * @param edcSpecificPane link to the edc-specific pane
     * @return the left side pane
     */
    private Pane generateLeftSidePane(EDCSpecificPane edcSpecificPane){
        // create the item tree
        CheckTreeView<CodebookItem> checkTreeView = createItemTree(edcSpecificPane);

        CustomTextField searchTextField = new CustomTextField();
        searchTextField.setPromptText(I18N.getLanguageText("languageTabSearchPrompt"));
        searchTextField.setLeft(new FontIcon(Material2MZ.SEARCH));
        HBox.setHgrow(searchTextField, Priority.ALWAYS);

        // create the eventHandler which searches the tree based on the textfield's text content
        EventHandler<ActionEvent> actionEventEventHandler = e -> searchCheckTree((CheckBoxTreeItem<CodebookItem>) checkTreeView.getRoot(), searchTextField.getText());
        searchTextField.setOnAction(actionEventEventHandler);

        // one compact row: the search field and icon buttons (with tooltips), so the tree gets as much space as possible
        Button searchButton = iconButton(I18N.getLanguageText("languageTabSearch"), Material2MZ.SEARCH);
        searchButton.setOnAction(actionEventEventHandler);

        Button expandTreeButton = iconButton(I18N.getLanguageText("languageTabExpand"), Material2MZ.UNFOLD_MORE);
        expandTreeButton.setOnAction(e->expandCheckTree(checkTreeView.getRoot()));

        Button collapseTreeButton = iconButton(I18N.getLanguageText("languageTabCollapse"), Material2MZ.UNFOLD_LESS);
        collapseTreeButton.setOnAction(e->collapseCheckTree(checkTreeView.getRoot()));

        Button itemDetailsButton = iconButton(I18N.getLanguageText("languageTabItemDetails"), Material2AL.INFO);
        itemDetailsButton.setOnAction(e->PropertiesDialog.showWindow());

        HBox toolbar = new HBox(2, searchTextField, searchButton, expandTreeButton, collapseTreeButton, itemDetailsButton);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        HBox.setMargin(searchTextField, new javafx.geometry.Insets(0, 4, 0, 0));

        // the tree takes all remaining space
        VBox.setVgrow(checkTreeView, Priority.ALWAYS);
        VBox vBox = new VBox(6, toolbar, checkTreeView);
        vBox.getStyleClass().add("tree-side");
        return vBox;
    }

    /**
     * create a small flat icon button with a tooltip
     * @param tooltip the tooltip, which explains what the button does
     * @param ikon    icon of the button
     * @return the button
     */
    private Button iconButton(String tooltip, Ikon ikon){
        Button button = new Button(null, new FontIcon(ikon));
        button.getStyleClass().addAll(Styles.BUTTON_ICON, Styles.FLAT);
        button.setTooltip(new Tooltip(tooltip));
        button.setMinWidth(Region.USE_PREF_SIZE);
        return button;
    }

    /**
     * perform a search in the tree
     * @param rootNode   root of our tree
     * @param searchText text to search for
     */
    private void searchCheckTree(CheckBoxTreeItem<CodebookItem> rootNode, String searchText){
        // clear search
        searchMatches.clear();

        // collapse the tree to ensure only branches and leafs with hits will be visible
        collapseCheckTree(rootNode);

        // search only if there's text in the textfield
        if (!searchText.isEmpty()) {
            // search for matching nodes and put them in searchMatches
            // or add to searchMatches straight away?
            Set<CheckBoxTreeItem<CodebookItem>> matches = new HashSet<>();
            searchMatchingItems(rootNode, matches, searchText);
            searchMatches.addAll(matches);
        }
        else{
            rootNode.setExpanded(true);
        }
    }

    /**
     * recursive search of the tree
     * @param searchNode  the node we're currently analysing
     * @param matches     a temporary set in which we store all the matches found
     * @param searchValue the value we're looking for
     */
    private void searchMatchingItems(CheckBoxTreeItem<CodebookItem> searchNode, Set<CheckBoxTreeItem<CodebookItem>> matches, String searchValue) {
        // check whether the itemname of the node we're looking at contains the search string. This is case insensitive.
        if (searchNode.getValue().getItemName().toLowerCase().contains(searchValue.toLowerCase())) {
            // add the node and ensure it is visible in the tree (expand all its parents)
            matches.add(searchNode);
            expandRoute(searchNode);
        }
        // search all the children for matches
        for (TreeItem<CodebookItem> child : searchNode.getChildren()) {
            searchMatchingItems((CheckBoxTreeItem<CodebookItem>)child, matches, searchValue);
        }
    }

    /**
     * expand all nodes from this node to the root of the tree
     * @param searchNode current node
     */
    private void expandRoute(TreeItem<CodebookItem> searchNode){
        searchNode.setExpanded(true);
        if(searchNode.getParent()!=null){
            expandRoute(searchNode.getParent());
        }
    }

    /**
     * collapses all nodes in the tree
     * @param treeItem current node
     */
    private void collapseCheckTree(TreeItem<CodebookItem> treeItem){
        treeItem.setExpanded(false);
        treeItem.getChildren().forEach(e->collapseCheckTree(e));
    }

    /**
     * expands all nodes in the tree
     * @param treeItem current node
     */
    private void expandCheckTree(TreeItem<CodebookItem> treeItem){
        treeItem.setExpanded(true);
        treeItem.getChildren().forEach(e->expandCheckTree(e));
    }

    /**
     * create the item tree which will allow a user to select items
     * @param edcSpecificPane pane which will be used for the actions
     * @return the item tree
     */
    private CheckTreeView<CodebookItem> createItemTree(EDCSpecificPane edcSpecificPane){
        // get a graphical tree representation
        CheckTreeView<CodebookItem> checkTreeView = new SearchableTreeView(CodebookManager.getInstance().getCodebookTree(key));
        // dense: smaller rows, so more of the tree is visible
        checkTreeView.getStyleClass().addAll("item-tree", Styles.DENSE);

        // add listeners
        addTreeItemListener((CheckBoxTreeItem<CodebookItem>)checkTreeView.getRoot(), checkTreeView, edcSpecificPane);
        addTreeListener(checkTreeView, edcSpecificPane);

        return checkTreeView;
    }

    /**
     * listener when highlighting an item in the selection tree
     * @param checkTreeView the tree
     * @param edcSpecificPane the right side pane
     */
    private void addTreeListener(CheckTreeView<CodebookItem> checkTreeView, EDCSpecificPane edcSpecificPane){
        checkTreeView.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {
                    if(newValue!=null) {
                        NodeType nodeType = newValue.getValue().getNodeType();
                        if(nodeType.equals(NodeType.GROUPITEM)){
                            stateTracker.showInfoGroup(newValue.getValue(), key, edcSpecificPane);
                        }
                        else if (nodeType.equals(NodeType.LEAFINFOITEM)){
                            stateTracker.showInfoLeaf(newValue.getValue(), key, edcSpecificPane);
                        }
                        else{
                            stateTracker.showItem(newValue.getValue(), key, edcSpecificPane);
                        }
                        // update the Properties Dialog to reflect the newly selected item
                        updatePropertiesDialogWindow();
                    }
                });
    }

    /**
     * listener for when selecting an item in the selection tree
     * @param checkBoxTreeItem the checkbox item which can be selected
     * @param checkTreeView the tree
     * @param edcSpecificPane the right side pane
     */
    private void addTreeItemListener(CheckBoxTreeItem<CodebookItem> checkBoxTreeItem, CheckTreeView<CodebookItem> checkTreeView, EDCSpecificPane edcSpecificPane){
            checkBoxTreeItem.selectedProperty().addListener((observable, oldValue, newValue) -> {
                if(newValue){
                    stateTracker.selectItem(checkBoxTreeItem.getValue(), key, edcSpecificPane);
                }
                else{
                    stateTracker.deselectItem(checkBoxTreeItem.getValue(), key, edcSpecificPane);
                }
                // check whether the user is allowed to proceed to the next page
                selectItemsPage.checkMayProceed();
            });

        // get the children and add listeners to them as well
        for(TreeItem<CodebookItem> child:checkBoxTreeItem.getChildren()){
            addTreeItemListener((CheckBoxTreeItem<CodebookItem>)child, checkTreeView, edcSpecificPane);
        }
    }

    /**
     * inner class for searchable tree representation
     */
    final class SearchableTreeView extends CheckTreeView<CodebookItem>{

        /**
         * constructor for the searchable tree
         * @param codebookStructureRootNode the root of the codebookstructure
         */
        SearchableTreeView(CodebookStructureNode codebookStructureRootNode){
            // create the tree view
            super(new CheckBoxTreeItem<>(codebookStructureRootNode.getValue()));
            setup(codebookStructureRootNode);
        }

        private void setup(CodebookStructureNode codebookStructureRootNode){
            // get the root node which we just created in the constructor
            CheckBoxTreeItem<CodebookItem> rootNode = (CheckBoxTreeItem<CodebookItem>) this.getRoot();
            // call recursive function which will add nodes to the checkbokx tree
            generateGUITree(codebookStructureRootNode, rootNode);
            // expand the root node
            rootNode.setExpanded(true);
            // set the cell factory of our view to the SearchHighlightingTreeCell to allow for our
            // custom styling for searching items
            setCellFactory(tv -> new MyCell(this));
        }

        /**
         * recursive tree construction based on the codebook tree structure nodes
         * this function basically creates a checkboxtree representation of the codebookstructure tree
         * @param codebookStructureNode current tree structure node
         * @param checkBoxTreeItem      current checkbox tree node
         */
        private void generateGUITree(CodebookStructureNode codebookStructureNode, CheckBoxTreeItem<CodebookItem> checkBoxTreeItem){
            // for all children of the current node
            for(CodebookStructureNode childCodebookStructureNode:codebookStructureNode.getChildren()){
                // create a new CheckBoxTreeItem with a CodebookItem
                CheckBoxTreeItem<CodebookItem> childCheckBoxTreeItem = new CheckBoxTreeItem<>(childCodebookStructureNode.getValue());
                // add the children to our current checkBoxTreeIten
                checkBoxTreeItem.getChildren().add(childCheckBoxTreeItem);
                // recursive call
                generateGUITree(childCodebookStructureNode, childCheckBoxTreeItem);
            }
        }

        /**
         *  customised checkbox tree cells that allow for highlighting
         *  based on <a href="https://stackoverflow.com/questions/34914058/javafx-how-to-highlight-certain-items-in-a-treeview">...</a>
         *  due to it being an inner class instead of a static nested class , we can directly access the searchMatches
         *  defined in the top class
         */
        class MyCell extends TreeCell<CodebookItem> {

            private final CheckBox checkBox = new CheckBox();

            private BooleanProperty currentSelectedBinding;

            // only need this if you are using the indeterminateProperty() of your
            // CheckBoxTreeItems
            private BooleanProperty currentIndeterminateBinding ;
            private BooleanBinding booleanBinding;

            public MyCell(CheckTreeView<CodebookItem> checkTreeView) {
                // define a specific style for a different state
                PseudoClass searchMatch = PseudoClass.getPseudoClass("search-match");

                // initialize binding. Evaluates to true if searchMatchesObservableSet contains the current treeItem.
                // treeItemProperty changes when e.g. the nodes are collapsed / expanded
                // searchMatches changes when we do the search (since items are added/removed from the list)
                // using only the treeItemProperty would probably suffice, since we're collapsing the tree and
                // opening the relevant nodes when we search
                booleanBinding = Bindings.createBooleanBinding(() ->
                                searchMatches.contains(getTreeItem()), // this is computed
                        treeItemProperty(), // when this changes
                        searchMatches // or when this changes
                );

                // add a listener to the booleanBinding to observe the changes
                // the listener updates pseudoclass
                booleanBinding.addListener((observable, oldValue, newValue) ->
                        pseudoClassStateChanged(searchMatch, newValue)
                );


                // add extra event handling to the checkbox
                checkBox.setOnMousePressed(event -> {
                    TreeItem<CodebookItem> treeItem = ((MyCell)checkBox.getParent()).getTreeItem();
                    CodebookItem codebookItem = treeItem.getValue();
                    stateTracker.setTriggerCodebookItem(codebookItem);
                    checkTreeView.getSelectionModel().select(treeItem);
                });
            }

            @Override
            protected void updateItem(CodebookItem item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item.getItemName());
                    setGraphic(checkBox);
                    if (currentSelectedBinding != null) {
                        checkBox.selectedProperty().unbindBidirectional(currentSelectedBinding);
                    }
                    if (currentIndeterminateBinding != null) {
                        checkBox.indeterminateProperty().unbindBidirectional(currentIndeterminateBinding);
                    }
                    if (getTreeItem() instanceof CheckBoxTreeItem) {
                        CheckBoxTreeItem<?> cbti = (CheckBoxTreeItem<?>) getTreeItem();
                        currentSelectedBinding = cbti.selectedProperty();
                        checkBox.selectedProperty().bindBidirectional(currentSelectedBinding);
                        currentIndeterminateBinding = cbti.indeterminateProperty();
                        checkBox.indeterminateProperty().bindBidirectional(currentIndeterminateBinding);
                    }
                }
            }
        }
    }
}
