package com.project.antifraud.config;
import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;
// this is our JAX-rs app activator where we define the base path and we scann for rest resources
@ApplicationPath("/api")
    public class CardFraudDetection extends Application{

    }
