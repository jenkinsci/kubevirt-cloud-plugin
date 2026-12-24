/*
 * The MIT License
 *
 * Copyright (c) Red Hat, Inc.
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */

package io.jenkins.plugins.kubevirt;

import java.util.ArrayList;
import java.util.List;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.HtmlPage;
import org.jvnet.hudson.test.JenkinsRule;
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
        try (JenkinsRule.WebClient wc = jenkins.createWebClient()) {
            HtmlPage page = wc.goTo("manage/cloud/test-cloud/");
            DomElement tab = page.querySelectorAll(".jenkins-tabs__tab").stream()
                    .map(DomElement.class::cast)
                    .filter(t -> t.querySelector(".jenkins-tabs__label").getTextContent().trim().equals("VM Templates"))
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
