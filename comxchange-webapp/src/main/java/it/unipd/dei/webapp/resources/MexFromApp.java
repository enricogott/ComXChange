package it.unipd.dei.webapp.resources;
/*
 * Copyright 2018-2023 University of Padua, Italy
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import com.fasterxml.jackson.core.JsonGenerator;

import java.io.IOException;
import java.io.OutputStream;

/**
 * This is a message (in a specific case it can be an error mex)
 */
public class MexFromApp extends AbstractResource{
    /**
     * The message text
     */
    private final String mex_text;
    /**
     * The code of the error, if any
     */
    private final String errorCode;

    /**
     * Additional info about the error, if any
     */
    private final String errorInfo;

    /**
     * Indicates whether the message is about an error or not.
     */
    private final boolean isError;
    /**
     * Creates an error message.
     *
     * @param text
     *            the content of the mex
     * @param errorCode
     *            the code of the error.
     * @param errorInfo
     *            additional details about the error.
     */
    public MexFromApp(final String text, final String errorCode, final String errorInfo) {
        this.mex_text = text;
        this.errorCode = errorCode;
        this.errorInfo = errorInfo;
        this.isError = true;
    }


    /**
     * Creates a generic message that it's not an error
     *
     * @param text
     *            the message.
     */
    public MexFromApp(final String text) {
        this.mex_text = text;
        this.errorCode = null;
        this.errorInfo = null;
        this.isError = false;
    }


    /**
     * Returns the message.
     *
     * @return the message.
     */
    public final String getMessage() {
        return mex_text;
    }

    /**
     * Returns the code of the error, if any.
     *
     * @return the code of the error, if any, {@code null} otherwise.
     */
    public final String getErrorCode() {
        return errorCode;
    }

    /**
     * Returns additional information about the error, if any.
     *
     * @return additional information about the error, if any, {@code null} otherwise.
     */
    public final String getErrorDetails() {
        return errorInfo;
    }

    /**
     * Indicates whether the message is about an error or not.
     *
     * @return {@code true} is the message is about an error, {@code false} otherwise.
     */
    public final boolean isError() {
        return isError;
    }

    @Override
    protected void writeJSON(final OutputStream out) throws IOException {

        final JsonGenerator jg = JSON_FACTORY.createGenerator(out);

        jg.writeStartObject();

        jg.writeFieldName("message");

        jg.writeStartObject();

        jg.writeStringField("message", mex_text);

        if(errorCode != null) {
            jg.writeStringField("error-code", errorCode);
        }

        if(errorInfo != null) {
            jg.writeStringField("error-details", errorInfo);
        }

        jg.writeEndObject();

        jg.writeEndObject();

        jg.flush();
    }

}
