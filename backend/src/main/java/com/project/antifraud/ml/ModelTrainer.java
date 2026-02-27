package com.project.antifraud.ml;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.List;
import java.nio.file.Path;
import java.util.Properties;
import javax.ejb.Stateless;
import javax.inject.Inject;
import com.project.antifraud.features.FeatureSchema;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import com.project.antifraud.features.FeatureVector;

@Stateless
public class ModelTrainer{
    @Inject
    private DatasetLoader loader;
    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
    public void trainAndSave (Path modelPath, int epochs, int batchSize,double lr, int maxRows)throws Exception{
     int featureCount= getFeatureCount();
  
     double [] w = new double[featureCount];
     double b =0.0;
     double wPos=10.0;
     double wNeg=1.0;
     int totalSeen=0;
     long totalRows = loader.countAll();
     long totalSteps = computeTotalSteps(totalRows,epochs, maxRows);
     long startMs=System.currentTimeMillis();
      


     for ( int epoch = 0; epoch < epochs; epoch++){
        int offset=0;
        while (true){
            if (maxRows > 0 && totalSeen >= maxRows)break;
            List<DatasetLoader.Example> batch =loader.loadBatch(offset,batchSize);
            if ( batch.isEmpty())break;
            offset+=batch.size();
            totalSeen += batch.size();
            if (shouldLogProgress(totalSeen, totalSteps,batch.size(), batchSize)){
                 logTrainProgress(totalSeen, totalSteps, startMs, epoch+1, epochs);
            }
    //         if (totalSteps > 0 && (totalSeen % (batchSize * 20) == 0 || batch.size() < batchSize)) {
    // logTrainProgress(totalSeen, totalSteps, startMs, epoch + 1, epochs);


            b = trainBatch(batch,w,b,lr,wPos,wNeg);
            // for ( DatasetLoader.Example ex : batch){
            //     double p =sigmoid(dot(w,ex.x)+b);
            //     double err = p -ex.y;
            //     double weight = (ex.y==1)? wPos : wNeg;
            //     for ( int  i = 0; i < w.length; i++){
            //         w[i] -= lr * weight * err * ex.x[i];

            //     }
            //     b-= lr*weight * err;
            // }

            if (batch.size()< batchSize) break;
         }
     }
     saveModel(modelPath,w,b);
    }
    private static void saveModel(Path path, double[]w,double b ) throws Exception {
        Properties p =new Properties();
        p.setProperty("bias", Double.toString(b));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i< w.length;i++){
            if (i>0) sb.append(",");
            sb.append(w[i]);
        }
        p.setProperty("weights", sb.toString());
        Files.createDirectories(path.getParent());
        try(OutputStream os = Files.newOutputStream(path)){
            p.store(os,"LogisticReg model");
        }
    }
    private int  getFeatureCount(){
        return FeatureSchema.toArray(new FeatureVector(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)).length;
    }
    private long computeTotalSteps(long totalRows, int epochs, int maxRows){
        return (maxRows > 0) ? Math.min((long) maxRows,totalRows) : totalRows * (long)epochs;
    }
    private boolean shouldLogProgress(int totalSeen,long totalSteps, int currentBatchSize,int batchSize){
       return  totalSteps > 0 && (totalSeen % (batchSize * 20) == 0 || currentBatchSize < batchSize);
    }
    private double trainBatch (List<DatasetLoader.Example> batch, double [] w,double b,double lr,double wPos, double wNeg ){
        for ( DatasetLoader.Example ex : batch){
                 double p =sigmoid(dot(w,ex.x)+b);
                 double err = p -ex.y;
                 double weight = (ex.y==1)? wPos : wNeg;
                 for ( int  i = 0; i < w.length; i++){
                     w[i] -= lr * weight * err * ex.x[i];

                 }
               b-= lr*weight * err;
    }
    return b;
    }
    private static double dot (double []w, double x []){
        double s =0.0;
         for (int i = 0;  i < w.length; i++ ) s+=w[i]*x[i];
         return s;
    }
    private static double sigmoid(double z){
        if (z < -30) return 1e-13;
        if (z > 30)return 1.0 -1e-13;
        return 1.0/(1.0 + Math.exp(-z));
    }

    private static void logTrainProgress(long seen, long total, long startMs, int epoch, int epochs) {
    long elapsedSec = (System.currentTimeMillis() - startMs) / 1000;
    double rate = elapsedSec > 0 ? (seen / (double) elapsedSec) : 0.0;

    double pct = total > 0 ? Math.min(1.0, seen / (double) total) : 0.0;
    int width = 30;
    int filled = (int) Math.round(pct * width);
    StringBuilder bar = new StringBuilder("[");
    for (int i = 0; i < width; i++) bar.append(i < filled ? '=' : ' ');
    bar.append(']');

    long etaSec = rate > 0 && total > 0 ? (long) ((total - seen) / rate) : -1;

    System.out.printf(
        "TRAIN %s %d/%d (%.1f%%) epoch=%d/%d elapsed=%ds eta=%ds rate=%.1f/s%n",
        bar, seen, total, pct * 100.0, epoch, epochs, elapsedSec, etaSec, rate
    );
}
}
