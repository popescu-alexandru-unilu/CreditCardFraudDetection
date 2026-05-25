import React, { useState} from "react";
import TransferForm from "./components/TransferForm";

import { submitTransfer } from "./services/api";



export default function App(){
    //list for dropdown 
   
         const [result,setResult]=useState(null);//score result
    const [loading,setLoading]= useState(false);
    const[error,setError]=useState("");
    

async function handleSubmit(payload){
    setError("");
    setLoading(true);
    try{
       setResult (await submitTransfer(payload));
    

        // await loadTransfers(filters);
    }catch(e){
        setError(e.message);
    }finally{
        setLoading(false);
    }
}



return (
<main className="app">
    <header>
        <p className="eyebrow">Credit Card Fraud Detection</p>
        <h1>MVP</h1>
        <p>Java EE +Oracle </p>
    </header>
          {error && <div className="error">{error}</div>}
          <TransferForm onSubmit={handleSubmit} isSubmitting={loading}  />
    {result && (
        <section className="panel">
            <h2>Latest Assessment</h2>
            <div className="resultGrid">
                <div><strong> TransactionId</strong>
                    <div>{result.transactionId}</div>
                    </div>
                <div>
                    <strong>Decision</strong>
                    <div className={`badge large ${result.decision?.toLowerCase() }`}>
                    {result.decision}

                    
                    </div>
                    </div>
            
            <div>
                <strong>Risk Score</strong>
                <div>{result.riskScore}</div>
            </div>
            <div>
                <strong>Model Used</strong><div>{result.modelUsed}</div>
            </div>
            <div>
                <strong>Scoring Path</strong><div>{result.scoringPath}</div>
            </div>
            <div>
                <strong>Threshold</strong><div>{result.threshold}</div></div>
                
            
            </div>
        </section>
    )}

    
</main>
);
}