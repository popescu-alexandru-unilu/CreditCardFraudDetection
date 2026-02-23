 package  com.project.antifraud.importer;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.annotation.Resource;
import javax.ejb.TransactionManagement;
import javax.ejb.TransactionManagementType;
import javax.transaction.UserTransaction;
import com.project.antifraud.entity.Transfer;
import com.project.antifraud.entity.TransferLabel;

 @Stateless
 @TransactionManagement(TransactionManagementType.BEAN)
 public class  IeeeCisImporter{
    @PersistenceContext(unitName="riskDetection")
    private EntityManager em;

    @Resource
    private UserTransaction utx;
    
    private final IeeeFieldMapper mapper = new IeeeFieldMapper();
    public ImportStats importData(Path transactionPath, Path identityPath, int batchSize)throws Exception{
        int bs =batchSize > 0 ? batchSize : 500;
         Map<String,IdentityMini> identityByT = loadIdentity(identityPath);
        
         int seen =0;
         int ok=0;
         int failed =0;
         
         try(CsvReader transaction = CsvReader.open(transactionPath)){
            int timeoutSec=Integer.parseInt(System.getProperty("ml.tx.timeout","7200"));
            long startMs=System.currentTimeMillis();
            long totalRows=countRows(transactionPath);
            int batch =0;
            CsvReader.CsvRow row;
            utx.setTransactionTimeout(timeoutSec);
            utx.begin();
            while ((row = transaction.read())!= null){
                seen++;
                batch++;
           try{ 
            String id= row.get("TransactionID");
             IdentityMini mini = (id ==null|| id.isBlank()) ? null : identityByT.get(id);
             MergedRow merged = new MergedRow(row, mini);
            
            IeeeFieldMapper.MappedTransfer mapped = mapper.map(merged);
            Transfer transfer = mapped.getTransfer();
            // to do store .mapped.getisFraud()
            em.persist(transfer);
            TransferLabel label=new TransferLabel(transfer.getId(),mapped.getIsFraud());
            label.setTransfer(transfer);
            em.persist(label);
            ok++;
            if (batch % bs == 0){
                em.flush();
                em.clear();
                utx.commit();
                logProgress(seen,totalRows,startMs);
                utx.setTransactionTimeout(timeoutSec);
                utx.begin();
            }
            }catch (Exception e){
                failed++;
            }
           }
           em.flush();
        em.clear();
        utx.commit();
        logProgress(seen,totalRows,startMs);
        return new ImportStats(seen,ok,failed);
    }catch (Exception e){
        try{utx.rollback();}catch (Exception ignore){}
        throw e;
        }
        
    }
    
    

   private  Map<String,IdentityMini> loadIdentity(Path identityPath)throws IOException{
    Map<String,IdentityMini> map= new HashMap<>();
    try(CsvReader identity = CsvReader.open(identityPath)){
        CsvReader.CsvRow row;
        while ((row = identity.read())!= null){
            String id= row.get("TransactionID");
            if (id == null) continue;
            map.put(id, new IdentityMini(
                row.get("DeviceType"),
                row.get("DeviceInfo"),
                row.get("P_emaildomain")

            ));
            
   }
   }
   return map;
   }

    static final class IdentityMini{
        final String deviceType;
        final String deviceInfo;
        final String emailDomain;
        IdentityMini(String deviceType, String deviceInfo,String emailDomain){
            this.deviceType =deviceType;
            this.deviceInfo =deviceInfo;
            this.emailDomain = emailDomain;
        }
    }
    static final  class MergedRow implements IeeeFieldMapper.RowView{
        private final CsvReader.CsvRow transaction;
        private final IdentityMini id;

         MergedRow(CsvReader.CsvRow transaction, IdentityMini id) {
            this.transaction = transaction;
            this.id = id;
        }
        @Override
        public String get(String column){
            if("DeviceType".equals(column)){
                return id==null?null:id.deviceType;
            }
            if ("DeviceInfo".equals(column)){
                return id == null ? null : id.deviceInfo;
            }
            if ("P_emaildomain".equals(column)){
                return id == null ? null :id.emailDomain;
            }
            return transaction.get(column);
        }
        
    }
    public static final class ImportStats{
        public final int seen,inserted,failed;
        public ImportStats(int seen, int inserted, int failed){
            this.seen=seen;
            this.inserted=inserted;
            this.failed=failed;
        }
    }
    private static long countRows(Path path){
        try(java.io.BufferedReader br = java.nio.file.Files.newBufferedReader(path)){
            long count =0;
            boolean first =true;
            String line;
            while ((line = br.readLine()) != null){
                if (first){first=false;continue;}
                if (!line.isBlank())count++;
            }
            return count;
        }catch (Exception e){
            return -1;
        }
    }

    private static void logProgress(long seen, long total, long startMs) {
    long elapsedSec = (System.currentTimeMillis() - startMs) / 1000;
    double rate = elapsedSec > 0 ? (seen / (double) elapsedSec) : 0.0;

    if (total > 0) {
        double pct = Math.min(1.0, seen / (double) total);
        int width = 30;
        int filled = (int) Math.round(pct * width);
        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < width; i++) bar.append(i < filled ? '=' : ' ');
        bar.append(']');
        long etaSec = rate > 0 ? (long) ((total - seen) / rate) : -1;

        System.out.printf("IMPORT %s %d/%d (%.1f%%) elapsed=%ds eta=%ds rate=%.1f/s%n",
                bar, seen, total, pct * 100.0, elapsedSec, etaSec, rate);
    } else {
        System.out.printf("IMPORT %d rows elapsed=%ds rate=%.1f/s%n",
                seen, elapsedSec, rate);
    }
    }
    }