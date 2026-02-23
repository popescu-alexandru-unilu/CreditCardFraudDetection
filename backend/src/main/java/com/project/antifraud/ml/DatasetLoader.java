package  com.project.antifraud.ml;
import java.util.List;
import java.util.ArrayList;
import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import com.project.antifraud.entity.Transfer;
import com.project.antifraud.entity.TransferLabel;
import com.project.antifraud.features.FeatureVector;
import com.project.antifraud.features.FeatureBuilder;
import com.project.antifraud.features.FeatureSchema;

@Stateless
public  class DatasetLoader{
@PersistenceContext(unitName= "riskDetection")
private EntityManager em;
@Inject
private FeatureBuilder featureBuilder;
public List<Example>loadBatch(int offset, int limit){
    TypedQuery<TransferLabel> q = em.createQuery(
        "select l from TransferLabel l join fetch l.transfer",
        TransferLabel.class);
    q.setFirstResult(offset);
    q.setMaxResults(limit);

    List<TransferLabel> rows = q.getResultList();
    List<Example> out =   new ArrayList<>(rows.size());

    for (TransferLabel l : rows ){
        Transfer t = l.getTransfer();
        FeatureVector fv = featureBuilder.build(t);
        out.add(new Example(FeatureSchema.toArray(fv),l.getIsFraud()));
    }
    return out;
}
public long countAll() {
    return em.createQuery("select count(l) from TransferLabel l", Long.class)
             .getSingleResult();
}

public static final class Example{
    public final double[] x;
    public final int y;
    public Example(double[]x, int y){this.x=x;this.y=y;}
}
}