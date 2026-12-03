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

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.ext.Provider;

/**
 * A resource class which is also a provider and does not declare a scope.
 */
@Provider
@Path("/resource-provider")
public class ResourceProviderFilter extends InstanceIdFilter {

    public static final String HEADER = "resource-provider-instance";

    public ResourceProviderFilter() {
        super(HEADER);
    }

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String get() {
        return "resource-provider";
    }
}
