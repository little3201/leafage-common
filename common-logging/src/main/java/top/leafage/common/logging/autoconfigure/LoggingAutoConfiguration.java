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
 */

package top.leafage.common.logging.autoconfigure;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import top.leafage.common.logging.aspect.OperationLogAspect;
import top.leafage.common.logging.event.OperationLogEvent;
import top.leafage.common.logging.listener.OperationLogListener;

import java.util.function.Consumer;

/**
 * logging auto configuration
 *
 * @author wq li
 */
@Configuration
public class LoggingAutoConfiguration {

    /**
     * Registe a {@link OperationLogAspect} bean
     *
     * @param eventPublisher The {@link ApplicationEventPublisher} publisher
     * @return a {@link OperationLogAspect} bean
     */
    @Bean
    @ConditionalOnMissingBean
    public OperationLogAspect operationLogAspect(ApplicationEventPublisher eventPublisher) {
        return new OperationLogAspect(eventPublisher);
    }

    /**
     * Registe a {@link OperationLogListener} bean
     *
     * @param consumer The {@link OperationLogEvent } publisher
     * @return a {@link OperationLogListener} bean
     */
    @Bean
    @ConditionalOnMissingBean(OperationLogListener.class)
    public OperationLogListener operationLogListener(Consumer<OperationLogEvent> consumer) {
        return new OperationLogListener(consumer);
    }
}
