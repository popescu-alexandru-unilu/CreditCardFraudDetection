package com.project.antifraud.service;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.ejb.Asynchronous;
import javax.ejb.EJB;
import javax.annotation.PostConstruct;
import javax.ejb.Singleton;
import javax.ejb.Startup;
import javax.inject.Inject;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;

import com.project.antifraud.importer.IeeeCisImporter;
import com.project.antifraud.ml.ModelTrainer;
@Singleton
@Startup
public class MlStartup{
    @Inject private IeeeCisImporter importer;
    @Inject private ModelTrainer trainer;
    @EJB private MlStartup self;
    @PostConstruct
    public void init(){
        if (!Boolean.getBoolean("ml.autorun"))return;
        self.runTraining();}
        @Asynchronous
        
        @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
        public void runTraining(){
            System.out.println("TRAINING START");
        
        try{Path dir =Paths.get(System.getProperty("import.dir"));
        int importBatch = intProp("ml.import.batch",500);
        int epochs = intProp("ml.epochs",10);
        int batch =intProp("ml.batch",500);
        double lr = doubleProp("ml.lr",0.0005);
        int maxRows =intProp("ml.maxRows",0);
        importer.importData(
            dir.resolve("train_transaction.csv"),
            dir.resolve("train_identity.csv"),
            importBatch
        );
        Path modelPath = Paths.get(System.getProperty("model.path"));
        trainer.trainAndSave(modelPath,epochs,batch,lr,maxRows);
        System.out.println("TRAINING DONE");
        }catch(Exception e){
            e.printStackTrace();
        }

        }
        private static int intProp(String key,int def){
            String v =System.getProperty(key);
            if (v == null || v.isBlank()) return def;
            return Integer.parseInt(v.trim());
        }
        private static double doubleProp(String key, double def){
            String v =System.getProperty(key);
            if (v==null||v.isBlank()) return def;
            return Double.parseDouble(v.trim());
        }
    }

