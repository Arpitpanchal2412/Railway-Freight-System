package com.railway;

import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.core.StandardContext;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

import java.io.File;

/**
 * Embedded Apache Tomcat 10 Server Runner.
 * Enables 1-click execution inside VS Code, Eclipse, or IntelliJ IDEA
 * without requiring any external Tomcat installation.
 */
public class ServerRunner {

    private static final int PORT = 8080;
    private static final String CONTEXT_PATH = "/railway-freight-system";

    public static void main(String[] args) throws Exception {
        System.out.println("================================================================================");
        System.out.println(" Starting Embedded Apache Tomcat 10 for Railway Freight Management System...");
        System.out.println("================================================================================");

        Tomcat tomcat = new Tomcat();
        tomcat.setPort(PORT);
        tomcat.setBaseDir(new File("target/tomcat-embed").getAbsolutePath());
        tomcat.getConnector(); // Force connector initialization

        // Locate webapp directory
        File webappDir = new File("src/main/webapp");
        if (!webappDir.exists()) {
            webappDir = new File("railway-freight-system/src/main/webapp");
        }
        if (!webappDir.exists()) {
            System.err.println("ERROR: Could not locate webapp directory: " + webappDir.getAbsolutePath());
            return;
        }

        // Add Web Application Context
        StandardContext ctx = (StandardContext) tomcat.addWebapp(CONTEXT_PATH, webappDir.getAbsolutePath());
        ctx.setParentClassLoader(ServerRunner.class.getClassLoader());

        // Mount compiled classes to /WEB-INF/classes in the servlet context
        File additionWebInfClasses = new File("target/classes");
        if (!additionWebInfClasses.exists()) {
            additionWebInfClasses = new File("railway-freight-system/target/classes");
        }

        if (additionWebInfClasses.exists()) {
            WebResourceRoot resources = new StandardRoot(ctx);
            resources.addPreResources(new DirResourceSet(resources, "/WEB-INF/classes",
                    additionWebInfClasses.getAbsolutePath(), "/"));
            ctx.setResources(resources);
        }

        // Also add root redirect so http://localhost:8080/ immediately redirects to application
        StandardContext rootCtx = (StandardContext) tomcat.addWebapp("", webappDir.getAbsolutePath());
        rootCtx.setParentClassLoader(ServerRunner.class.getClassLoader());

        tomcat.start();

        System.out.println();
        System.out.println("********************************************************************************");
        System.out.println(" [SUCCESS] Application is now running on Apache Tomcat 10!");
        System.out.println();
        System.out.println("   --> Open in Browser: http://localhost:" + PORT + CONTEXT_PATH);
        System.out.println("   --> Direct Link:     http://localhost:" + PORT + "/login");
        System.out.println();
        System.out.println(" Default Credentials:");
        System.out.println("   Admin:    admin    / admin123");
        System.out.println("   Operator: operator1 / operator123");
        System.out.println("********************************************************************************");
        System.out.println();
        System.out.println("Press Ctrl + C in the terminal to stop the server.");

        tomcat.getServer().await();
    }
}
