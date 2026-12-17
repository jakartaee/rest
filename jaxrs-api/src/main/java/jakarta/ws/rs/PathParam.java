/*
 * Copyright (c) 2010 Oracle and/or its affiliates. All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v. 2.0, which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the
 * Eclipse Public License v. 2.0 are satisfied: GNU General Public License,
 * version 2 with the GNU Classpath Exception, which is available at
 * https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 */

package jakarta.ws.rs;

import java.io.Serial;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.enterprise.util.AnnotationLiteral;
import jakarta.enterprise.util.Nonbinding;
import jakarta.inject.Qualifier;

/**
 * Binds the value of a URI template parameter or a path segment containing the template parameter to a resource method
 * parameter, resource class field, or resource class bean property. The value is URL decoded unless this is disabled
 * using the {@link Encoded &#64;Encoded} annotation. A default value can be specified using the {@link DefaultValue
 * &#64;DefaultValue} annotation.
 *
 * The type of the annotated parameter, field or property must either:
 * <ul>
 * <li>Be {@link jakarta.ws.rs.core.PathSegment}, the value will be the final segment of the matching part of the path.
 * See {@link jakarta.ws.rs.core.UriInfo} for a means of retrieving all request path segments.</li>
 * <li>Be {@code List<jakarta.ws.rs.core.PathSegment>}, the value will be a list of {@code PathSegment} corresponding to
 * the path segment(s) that matched the named template parameter. See {@link jakarta.ws.rs.core.UriInfo} for a means of
 * retrieving all request path segments.</li>
 * <li>Be a primitive type.</li>
 * <li>Have a constructor that accepts a single String argument.</li>
 * <li>Have a static method named {@code valueOf} or {@code fromString} that accepts a single String argument (see, for
 * example, {@link Integer#valueOf(String)}).</li>
 * <li>Have a registered implementation of {@link jakarta.ws.rs.ext.ParamConverterProvider} JAX-RS extension SPI that
 * returns a {@link jakarta.ws.rs.ext.ParamConverter} instance capable of a "from string" conversion for the type.</li>
 * </ul>
 *
 * <p>
 * The injected value corresponds to the latest use (in terms of scope) of the path parameter. E.g. if a class and a
 * sub-resource method are both annotated with a {@link Path &#64;Path} containing the same URI template parameter, use
 * of {@code @PathParam} on a sub-resource method parameter will bind the value matching URI template parameter in the
 * method's {@code @Path} annotation.
 * </p>
 *
 * <p>
 * Because injection occurs at object creation time, use of this annotation on resource class fields and bean properties
 * is only supported for the default per-request resource class lifecycle. Resource classes using other lifecycles
 * should only use this annotation on resource method parameters.
 * </p>
 *
 * @author Paul Sandoz
 * @author Marc Hadley
 * @see Encoded &#64;Encoded
 * @see DefaultValue &#64;DefaultValue
 * @see jakarta.ws.rs.core.PathSegment
 * @see jakarta.ws.rs.core.UriInfo
 * @since 1.0
 */
@Target({ ElementType.PARAMETER, ElementType.METHOD, ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Qualifier
public @interface PathParam {

    /**
     * Defines the name of the URI template parameter whose value will be used to initialize the value of the annotated
     * method parameter, class field or property. See {@link Path#value()} for a description of the syntax of template
     * parameters.
     *
     * <p>
     * E.g. a class annotated with: {@code @Path("widgets/{id}")} can have methods annotated whose arguments are annotated
     * with {@code @PathParam("id")}.
     * </p>
     *
     * <p>
     * If the value is not specified (empty string), the name of the annotated element (parameter, field, or property)
     * will be used as the parameter name. This requires that parameter names are preserved in the bytecode, which can be
     * enabled using the {@code -parameters} compiler flag in Java 8+. If parameter names are not available at runtime
     * and no explicit value is provided, implementations MUST throw an exception during initialization with a clear error message
     * indicating that either an explicit parameter name must be provided or the {@code -parameters} compiler flag must be enabled.
     * </p>
     *
     * @return resource URI template parameter name, or an empty string indicating that the annotated element's name should be used.
     */
    @Nonbinding
    String value() default "";

    /**
     * Supports inline instantiation of the {@link PathParam} annotation.
     *
     * @since 5.0
     */
    final class Literal extends AnnotationLiteral<PathParam> implements PathParam {
        @Serial
        private static final long serialVersionUID = 1L;

        /**
         * Default PathParam literal
         */
        public static final PathParam INSTANCE = of("");

        private final String value;

        private Literal(final String value) {
            this.value = value;
        }

        /**
         * Obtain the literal of a PathParam annotation.
         *
         * @param value the path value
         *
         * @return the new literal path param
         */
        public static PathParam of(final String value) {
            return new Literal(value);
        }

        @Override
        public String value() {
            return value;
        }
    }
}
