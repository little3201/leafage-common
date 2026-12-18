/*
 * Copyright(c) 2019-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package top.leafage.common.logging.listener;

import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import top.leafage.common.logging.event.OperationLogEvent;
import top.leafage.common.logging.handler.OperationLogHandler;

/**
 * Operation log listener
 *
 * @author wq li
 * @since 0.4.4
 */
public class OperationLogListener {

    private final OperationLogHandler handler;

    public OperationLogListener(OperationLogHandler handler) {
        this.handler = handler;
    }

    /**
     * handle log.
     *
     * @param event log event.
     */
    @Async
    @EventListener
    public void handle(OperationLogEvent event) {
        handler.handle(event);
    }

}
