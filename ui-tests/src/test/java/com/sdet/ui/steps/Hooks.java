package com.sdet.ui.steps;

import com.sdet.ui.utils.DriverManager;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Hooks {

    @After
    public void tearDown(Scenario scenario) {
        if (scenario.isFailed()) {
            takeScreenshot(scenario.getName());
        }
        DriverManager.quitDriver();
    }

    private void takeScreenshot(String scenarioName) {
        try {
            byte[] screenshot = ((TakesScreenshot) DriverManager.getDriver())
                    .getScreenshotAs(OutputType.BYTES);

            Allure.addAttachment("Screenshot: " + scenarioName,
                    "image/png", new ByteArrayInputStream(screenshot), "png");

            Path screenshotDir = Paths.get("target", "screenshots");
            if (!Files.exists(screenshotDir)) Files.createDirectories(screenshotDir);
            String fileName = scenarioName.replaceAll("[^a-zA-Z0-9]", "_")
                    + "_" + System.currentTimeMillis() + ".png";
            Files.write(screenshotDir.resolve(fileName), screenshot);

        } catch (IOException e) {
            System.err.println("Failed to save screenshot: " + e.getMessage());
        }
    }
}