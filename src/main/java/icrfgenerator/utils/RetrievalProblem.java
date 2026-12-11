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

import icrfgenerator.codebook.CodebookRetrievalException;

import javax.net.ssl.SSLException;
import java.net.*;

/**
 * Determines what kind of problem occurred while retrieving a codebook, so the user can get a specific explanation
 * instead of a generic message.
 */
public final class RetrievalProblem {

    public enum Type {
        /** the server answered with an error 5xx: a problem on the server's side, usually temporary */
        SERVER_ERROR,
        /** 404 / 410: the codebook or version doesn't exist (anymore) */
        NOT_FOUND,
        /** another 4xx: the server refused the request */
        REQUEST_REFUSED,
        /** the server didn't answer in time */
        TIMEOUT,
        /** no connection could be made: offline, unknown host, firewall */
        NO_CONNECTION,
        /** a secure (https) connection could not be set up, e.g. due to a proxy */
        SECURE_CONNECTION,
        /** the server answered, but the data could not be read */
        INVALID_DATA,
        /** anything else */
        OTHER
    }

    private final Type type;
    private final int httpStatus;
    private final String codebookName;
    private final String source;
    private final String server;
    private final String url;
    private final Throwable rootCause;

    private RetrievalProblem(Type type, int httpStatus, String codebookName, String source, String server, String url, Throwable rootCause){
        this.type = type;
        this.httpStatus = httpStatus;
        this.codebookName = codebookName;
        this.source = source;
        this.server = server;
        this.url = url;
        this.rootCause = rootCause;
    }

    /**
     * analyse an exception (and its causes)
     * @param throwable the exception
     * @return the problem
     */
    public static RetrievalProblem of(Throwable throwable){
        Type type = null;
        int httpStatus = -1;
        String codebookName = "";
        String source = "";
        String server = "";
        String url = "";
        Throwable rootCause = throwable;

        // walk the chain of causes, the most specific (deepest) information wins
        for(Throwable t = throwable; t != null; t = t.getCause()){
            rootCause = t;
            if(t instanceof CodebookRetrievalException e){
                codebookName = e.getCodebookName();
                source = e.getSource();
                server = e.getServer();
            }
            if(t instanceof HttpStatusException e){
                httpStatus = e.getStatusCode();
                url = e.getUrl();
                type = httpStatus >= 500 ? Type.SERVER_ERROR
                        : (httpStatus == 404 || httpStatus == 410) ? Type.NOT_FOUND
                        : Type.REQUEST_REFUSED;
            }
            else if(t instanceof SocketTimeoutException){
                type = Type.TIMEOUT;
            }
            else if(t instanceof UnknownHostException || t instanceof ConnectException || t instanceof NoRouteToHostException
                    || t instanceof PortUnreachableException){
                type = Type.NO_CONNECTION;
            }
            else if(t instanceof SSLException){
                type = Type.SECURE_CONNECTION;
            }
            else if(type == null && isDataProblem(t)){
                type = Type.INVALID_DATA;
            }
            if(t.getCause() == t){
                break;
            }
        }
        return new RetrievalProblem(type == null ? Type.OTHER : type, httpStatus, codebookName, source, server, url, rootCause);
    }

    /**
     * whether the exception means the data could not be read (XML or ADL parse errors)
     * @param t the exception
     * @return true if it is a data problem
     */
    private static boolean isDataProblem(Throwable t){
        String className = t.getClass().getName();
        return t instanceof org.xml.sax.SAXException || className.endsWith("ParseException") || className.contains("adlparser");
    }

    public Type getType(){
        return type;
    }

    /**
     * @return the HTTP status code, or -1 if not applicable
     */
    public int getHttpStatus(){
        return httpStatus;
    }

    public String getCodebookName(){
        return codebookName;
    }

    public String getSource(){
        return source;
    }

    /**
     * @return the host name of the server (e.g. decor.nictiz.nl), or an empty string if unknown
     */
    public String getServerHost(){
        String address = !url.isEmpty() ? url : server;
        try {
            String host = URI.create(address.replace(" ", "%20")).getHost();
            return host == null ? "" : host;
        } catch (IllegalArgumentException e) {
            return "";
        }
    }

    public String getUrl(){
        return url;
    }

    /**
     * a short technical description of the underlying problem, e.g. for the details in the error message
     * @return the technical description
     */
    public String getTechnicalDetails(){
        String message = rootCause.getMessage() == null ? "" : rootCause.getMessage();
        return rootCause.getClass().getSimpleName() + (message.isEmpty() ? "" : ": " + message);
    }
}
