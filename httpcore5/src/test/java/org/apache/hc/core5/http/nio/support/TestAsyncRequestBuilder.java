/*
 * ====================================================================
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 * ====================================================================
 *
 * This software consists of voluntary contributions made by many
 * individuals on behalf of the Apache Software Foundation.  For more
 * information on the Apache Software Foundation, please see
 * <http://www.apache.org/>.
 *
 */

package org.apache.hc.core5.http.nio.support;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import org.apache.hc.core5.http.EntityDetails;
import org.apache.hc.core5.http.nio.AsyncRequestProducer;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class TestAsyncRequestBuilder {

    private static String formContentType(final Charset charset) throws Exception {
        final AsyncRequestProducer producer = AsyncRequestBuilder.post("/")
                .setCharset(charset)
                .addParameter("n", "caf\u00e9")
                .build();
        final AtomicReference<EntityDetails> entityDetailsRef = new AtomicReference<>();
        producer.sendRequest((request, entityDetails, context) -> entityDetailsRef.set(entityDetails), null);
        return entityDetailsRef.get().getContentType();
    }

    @Test
    void testFormEntityIsLabelledWithBuilderCharset() throws Exception {
        Assertions.assertThat(formContentType(StandardCharsets.UTF_8))
                .isEqualTo("application/x-www-form-urlencoded; charset=UTF-8");
    }

    @Test
    void testFormEntityIsLabelledWithDefaultCharset() throws Exception {
        Assertions.assertThat(formContentType(null))
                .isEqualTo("application/x-www-form-urlencoded; charset=ISO-8859-1");
    }

}
