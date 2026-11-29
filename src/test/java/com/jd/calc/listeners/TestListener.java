
package com.jd.calc.listeners;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import com.jd.calc.base.BaseTest;
import com.jd.calc.utils.ScreenshotUtil;

public class TestListener implements ITestListener {

    private static ExtentReports extent;

    private static final ConcurrentMap<ITestResult, ExtentTest> testMap =
            new ConcurrentHashMap<>();

    private static final String REPORT_PATH =
            "target/extent-reports/ExtentReport.html";

    @Override
    public synchronized void onStart(ITestContext context) {

        if (extent != null) {
            return;
        }

        try {
            Path reportDirectory =
                    Paths.get("target", "extent-reports");

            Files.createDirectories(reportDirectory);

            ExtentSparkReporter sparkReporter =
                    new ExtentSparkReporter(REPORT_PATH);

            sparkReporter.config().setDocumentTitle(
                    "Calculator Automation Report");

            sparkReporter.config().setReportName(
                    "Selenium Test Execution Report");

            extent = new ExtentReports();
            extent.attachReporter(sparkReporter);

            extent.setSystemInfo("Application", "Calculator");
            extent.setSystemInfo("Framework", "Selenium + TestNG");
            extent.setSystemInfo("Browser", "Chrome");
            extent.setSystemInfo("Execution", "Maven");

            System.out.println(
                    "Extent Report initialized: " +
                    Paths.get(REPORT_PATH).toAbsolutePath());

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to initialize Extent Reports", e);
        }
    }

    @Override
    public void onTestStart(ITestResult result) {

        ExtentTest test = extent.createTest(
                result.getMethod().getMethodName());

        testMap.put(result, test);

        test.info("Test execution started");
    }

    @Override
    public void onTestSuccess(ITestResult result) {

        ExtentTest test = testMap.get(result);

        if (test != null) {
            test.pass("Test passed successfully");
            testMap.remove(result);
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {

        ExtentTest test = testMap.get(result);

        if (test == null) {
            return;
        }

        test.fail("Test failed");

        if (result.getThrowable() != null) {
            test.fail(result.getThrowable());
        }

        Object instance = result.getInstance();

        if (instance instanceof BaseTest) {

            BaseTest baseTest = (BaseTest) instance;

            if (baseTest.getDriver() != null) {

                String screenshotPath =
                        ScreenshotUtil.captureScreenshot(
                                baseTest.getDriver(),
                                result.getMethod().getMethodName());

                if (screenshotPath != null) {

                    try {
                        test.fail(
                                "Failure Screenshot",
                                MediaEntityBuilder
                                        .createScreenCaptureFromPath(
                                                screenshotPath)
                                        .build());

                    } catch (Exception e) {
                        test.warning(
                                "Unable to attach screenshot: "
                                        + e.getMessage());
                    }
                }
            }
        }

        testMap.remove(result);
    }

    @Override
    public void onTestSkipped(ITestResult result) {

        ExtentTest test = testMap.get(result);

        if (test != null) {

            test.skip("Test skipped");

            if (result.getThrowable() != null) {
                test.skip(result.getThrowable());
            }

            testMap.remove(result);
        }
    }

    @Override
    public synchronized void onFinish(ITestContext context) {

        if (extent != null) {
            extent.flush();
            System.out.println(
                    "Extent Report generated: " +
                    Paths.get(REPORT_PATH).toAbsolutePath());
        }
    }
}
