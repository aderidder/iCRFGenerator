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

package icrfgenerator.codebook;

import icrfgenerator.settings.GlobalSettings;

/**
 * Retrieving a codebook (its versions or its items) failed. Keeps track of which codebook it was, so the user can be
 * told which codebook and source (e.g. ART-DECOR, openEHR) the problem is about. The cause is the actual problem.
 */
public class CodebookRetrievalException extends RuntimeException {
    private final String codebookName;
    private final String source;
    private final String server;

    public CodebookRetrievalException(String codebookName, Throwable cause){
        super("Retrieving codebook " + codebookName + " failed: " + (cause != null ? cause.getMessage() : ""), cause);
        this.codebookName = codebookName;
        this.source = safe(() -> GlobalSettings.getSource(codebookName));
        this.server = safe(() -> GlobalSettings.getServer(codebookName));
    }

    private static String safe(java.util.function.Supplier<String> supplier){
        try {
            String value = supplier.get();
            return value == null ? "" : value;
        } catch (RuntimeException e) {
            return "";
        }
    }

    public String getCodebookName(){
        return codebookName;
    }

    /**
     * @return the source of the codebook, e.g. ART-DECOR or openEHR
     */
    public String getSource(){
        return source;
    }

    /**
     * @return the server from which the codebook is retrieved
     */
    public String getServer(){
        return server;
    }
}
