/*
 * The MIT License — see source repository for full text.
 */

package io.jenkins.plugins.kubevirt;

import hudson.model.User;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import jenkins.model.Jenkins;
import jenkins.model.experimentalflags.UserExperimentalFlagsProperty;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.HtmlPage;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.MockAuthorizationStrategy;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@WithJenkins
class TemplatesTabTest {

    @Test
    void cloudPageHasTemplatesTab(JenkinsRule jenkins) throws Exception {
        KubeVirtCloud cloud = new KubeVirtCloud(
                "test-cloud",
                "https://kubernetes.default",
                "creds",
                "default",
                false,
                "10",
                true,
                List.of());
        KubeVirtTemplate template = new KubeVirtTemplate(
                null,
                "linux-vm",
                "linux",
                KubeVirtConfiguration.DISK_SOURCE_CONTAINER_DISK,
                "image:latest",
                null,
                null,
                "30Gi",
                KubeVirtConfiguration.ACCESS_MODE_RWX,
                "1",
                "2Gi",
                null,
                null,
                KubeVirtConfiguration.CONNECTION_DIRECT_SSH,
                "creds",
                "22",
                "/home/jenkins",
                null,
                null,
                "10",
                null,
                null,
                null,
                false,
                null,
                null);
        cloud.setTemplates(new ArrayList<>(List.of(template)));
        jenkins.jenkins.clouds.add(cloud);
        jenkins.jenkins.setSecurityRealm(jenkins.createDummySecurityRealm());
        jenkins.jenkins.setAuthorizationStrategy(new MockAuthorizationStrategy()
                .grant(Jenkins.ADMINISTER).everywhere().to("admin"));
        User.getById("admin", true)
                .addProperty(new UserExperimentalFlagsProperty(Map.of("new-agent-page.flag", "true")));

        try (JenkinsRule.WebClient wc = jenkins.createWebClient().login("admin")) {
            HtmlPage page = wc.goTo("manage/cloud/test-cloud/");
            DomElement tab = page.querySelectorAll(".jenkins-tabs__tab").stream()
                    .map(DomElement.class::cast)
                    .filter(t -> t.querySelector(".jenkins-tabs__label").getTextContent().equals("VM Templates"))
                    .findFirst()
                    .orElseThrow();
            assertEquals(jenkins.contextPath + "/manage/cloud/test-cloud/templates", tab.getAttribute("href"));

            HtmlPage templates = wc.goTo("manage/cloud/test-cloud/templates");
            assertEquals("test-cloud", templates.querySelector(".app-build-bar h1").getTextContent().trim());
            assertNotNull(templates.getAnchorByText("linux-vm"));

            HtmlPage newTemplate = wc.goTo("manage/cloud/test-cloud/new");
            assertNotNull(newTemplate.getFormByName("config"));
        }
    }
}
