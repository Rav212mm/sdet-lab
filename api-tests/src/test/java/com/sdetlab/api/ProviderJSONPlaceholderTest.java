package com.sdetlab.api;

import au.com.dius.pact.provider.junit5.HttpsTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactFolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;

@Provider("JSONPlaceholder")
@PactFolder("target/pacts")
public class ProviderJSONPlaceholderTest {

    @BeforeEach
    void setupTarget(PactVerificationContext context) {
        context.setTarget(new HttpsTestTarget("jsonplaceholder.typicode.com", 443));
    }

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void verifyPact(PactVerificationContext context) {
        context.verifyInteraction();
    }

    // Stan "post with id 1 exists" — JSONPlaceholder zawsze go ma, nic nie robimy
    @State("post with id 1 exists")
    void postWithId1Exists() { }
}