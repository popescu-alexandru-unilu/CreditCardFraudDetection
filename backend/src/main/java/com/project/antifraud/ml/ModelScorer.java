package com.project.antifraud.ml;
import java.nio.file.Paths;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Properties;
import java.nio.file.Path;
import javax.enterprise.context.ApplicationScoped;
import com.project.antifraud.features.FeatureVector;
import com.project.antifraud.features.FeatureSchema;

@ApplicationScoped
public class ModelScorer{
    private double [] w;
    private double b;
    private boolean loaded =false;
    private synchronized void ensureLoaded(){
        if (loaded) return;
        String path =System.getProperty(("model.path"));
        if (path == null || path.isBlank()){
            throw new IllegalStateException("model.path os required for ML/HYBRID scoring");
         
        } try{
            load(Paths.get(path));
        }catch (Exception e){
               throw new IllegalStateException("Failed to load model from"+path, e );
        }
    }
    
    public void load (Path modelPath)throws Exception{
        Properties p = new Properties();

        try(InputStream is =Files.newInputStream(modelPath)){
            p.load(is);
        }
        String [] parts =p.getProperty("weights", "").split(",");
        b = Double.parseDouble(p.getProperty("bias", "0"));
        w = new double[parts.length];
        for ( int i=0; i < parts.length; i++ ) w[i]=Double.parseDouble(parts[i]);
        loaded = true;
    }
    public double predictProba(FeatureVector fv){
        if (!loaded)ensureLoaded();
        double [] x = FeatureSchema.toArray(fv);
        double z =b;
        for (int i=0; i < w.length; i++) z+=w[i]*x[i];
        return sigmoid(z);
    }
    private static double sigmoid(double z){
        if (z < -30) return 1e-13;
        if (z > 30)return 1.0 -1e-13;
        return 1.0/(1.0 + Math.exp(-z));
    }
}