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

import java.net.URI;

import ee.jakarta.tck.ws.rs.lib.util.TestUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Singleton;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit5.container.annotation.ArquillianTest;
import org.jboss.arquillian.test.api.ArquillianResource;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;

/**
 * Tests the scopes of resource classes, providers and {@code Application} subclasses which are CDI beans.
 */
@ArquillianTest
@Tag("cdi")
class DefaultScopeIT {

    private static Client client;

    @ArquillianResource
    private URI baseUri;

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return ShrinkWrap.create(WebArchive.class, "rest-cdi-scope.war")
                .addClasses(ScopeApplication.class,
                        ScopeResource.class,
                        InstanceIdFilter.class,
                        DefaultScopeFilter.class,
                        SingletonScopeFilter.class,
                        DependentScopeFilter.class,
                        ResourceProviderFilter.class);
    }

    @BeforeAll
    static void createClient() {
        client = ClientBuilder.newClient();
    }

    @AfterAll
    static void closeClient() {
        if (client != null) {
            client.close();
        }
    }

    @BeforeEach
    void logStartTest(final TestInfo testInfo) {
        TestUtil.logMsg("STARTING TEST : %s".formatted(testInfo.getDisplayName()));
    }

    @AfterEach
    void logFinishTest(final TestInfo testInfo) {
        TestUtil.logMsg("FINISHED TEST : %s".formatted(testInfo.getDisplayName()));
    }

    /**
     * An {@code Application} subclass which does not declare a scope is {@code @ApplicationScoped}.
     */
    @Test
    void applicationDefaultScope() {
        assertScope(ApplicationScoped.class, ScopeApplication.class);
    }

    /**
     * A resource class which does not declare a scope is {@code @RequestScoped}.
     */
    @Test
    void resourceDefaultScope() {
        assertScope(RequestScoped.class, ScopeResource.class);
    }

    /**
     * A provider which does not declare a scope is {@code @ApplicationScoped}.
     */
    @Test
    void providerDefaultScope() {
        assertScope(ApplicationScoped.class, DefaultScopeFilter.class);
    }

    /**
     * A resource class which is also a provider and does not declare a scope is {@code @ApplicationScoped}.
     */
    @Test
    void resourceProviderDefaultScope() {
        assertScope(ApplicationScoped.class, ResourceProviderFilter.class);
    }

    /**
     * The {@code @Singleton} scope declared by a provider is retained.
     */
    @Test
    void singletonProviderScope() {
        assertScope(Singleton.class, SingletonScopeFilter.class);
    }

    /**
     * The {@code @Dependent} scope declared by a provider is retained.
     */
    @Test
    void dependentProviderScope() {
        assertScope(Dependent.class, DependentScopeFilter.class);
    }

    /**
     * The implementation uses a single instance of each provider for all requests of the application, including a
     * {@code @Dependent} provider.
     */
    @Test
    void singleInstance() {
        final MultivaluedMap<String, String> first = getInstanceHeaders();
        final MultivaluedMap<String, String> second = getInstanceHeaders();
        Assertions.assertAll(
                () -> assertSameInstance(first, second, DefaultScopeFilter.HEADER),
                () -> assertSameInstance(first, second, SingletonScopeFilter.HEADER),
                () -> assertSameInstance(first, second, DependentScopeFilter.HEADER)
        );
    }

    private void assertScope(final Class<?> expectedScope, final Class<?> type) {
        try (Response response = client.target(generateUri("scopes"))
                .queryParam("type", type.getName())
                .request(MediaType.TEXT_PLAIN_TYPE)
                .get()) {
            final String entity = response.readEntity(String.class);
            Assertions.assertEquals(Response.Status.OK.getStatusCode(), response.getStatus(), entity);
            Assertions.assertEquals(expectedScope.getName(), entity,
                    () -> "%s is not @%s".formatted(type.getSimpleName(), expectedScope.getSimpleName()));
        }
    }

    private MultivaluedMap<String, String> getInstanceHeaders() {
        try (Response response = client.target(generateUri("scopes/instance"))
                .request(MediaType.TEXT_PLAIN_TYPE)
                .get()) {
            final String entity = response.readEntity(String.class);
            Assertions.assertEquals(Response.Status.OK.getStatusCode(), response.getStatus(), entity);
            return new MultivaluedHashMap<>(response.getStringHeaders());
        }
    }

    private URI generateUri(final String path) {
        return UriBuilder.fromUri(baseUri).path(path).build();
    }

    private static void assertSameInstance(final MultivaluedMap<String, String> first,
            final MultivaluedMap<String, String> second, final String header) {
        final String firstId = first.getFirst(header);
        Assertions.assertNotNull(firstId, () -> "Header %s not found, the filter was not invoked".formatted(header));
        Assertions.assertEquals(firstId, second.getFirst(header),
                () -> "Header %s differs between requests, a new provider instance was used".formatted(header));
    }
}
