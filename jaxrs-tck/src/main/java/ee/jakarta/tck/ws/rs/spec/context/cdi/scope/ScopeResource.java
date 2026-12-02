/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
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

package ee.jakarta.tck.ws.rs.spec.context.cdi.scope;

import jakarta.enterprise.inject.spi.Bean;
import jakarta.enterprise.inject.spi.BeanContainer;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

/**
 * A resource which does not declare a scope. It returns the scope of the bean for the class named by the {@code type}
 * query parameter.
 */
@Path("/scopes")
public class ScopeResource {

    @Inject
    BeanContainer beanContainer;

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String scope(@QueryParam("type") final String type) throws ClassNotFoundException {
        final Bean<?> bean = beanContainer.resolve(beanContainer.getBeans(Class.forName(type)));
        return bean == null ? "none" : bean.getScope().getName();
    }

    @GET
    @Path("/instance")
    @Produces(MediaType.TEXT_PLAIN)
    public String instance() {
        return "instance";
    }
}
