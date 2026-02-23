import React, {useEffect, useState} from "react";
import TransferForm from "./components/TransferForm";
import TransferList from "./components/TransferList";
import { searchTransfer, submitTransfer } from "./services/api";
const DEFAULT_FILTERS ={
    approval: "",
    riskMinimum: "",
    riskMaximum: "",
    from: "",
    to: "",
    cardToken: "",
    vendorId: "",
    page: 0,
    size: 20,

};

function getAssessmentClass(result){
    const approval=result?.approval;
    return approval?approval.toLowerCase(): "";
}
export default function App(){
    const [lastResult,setLastResult]=useState(null);
    const[transfers,setTransfers]=useState([]);
    const[searchLoading,setSearchLoading]=useState(false);
    const[filters,setFilters]=useState(DEFAULT_FILTERS);
    const [loading,setLoading]= useState(false);
    const[error,setError]=useState("");
    async function loadTransfers(nextFilters){
        setError("");
        setSearchLoading(true);
        try{
            const data= await searchTransfer(nextFilters);
            console.log("Search res:",data);
            setTransfers(data);
        }catch(e){
            setError(e.message);
        }finally{
            setSearchLoading(false);
        }
    }

async function handleSubmit(payload){
    setError("");
    setLoading(true);
    try{
        const result = await submitTransfer(payload);
        setLastResult(result);

        await loadTransfers(filters);
    }catch(e){
        setError(e.message);
    }finally{
        setLoading(false);
    }
}
function handleFilterChange(e){
    const{name,value}=e.target;
    setFilters((prev)=>({...prev,[name]: value}));
}
function runSearch(){
    console.log("Run Search clicked", filters);
    loadTransfers(filters);
}
useEffect(()=>{
    loadTransfers(DEFAULT_FILTERS);
},[]);

const approvalClass =getAssessmentClass(lastResult);

return (
<main className="app">
    <header>
        <p className="eyebrow">Credit Card Fraud Detection</p>
        <h1>MVP</h1>
        <p>Java EE +Oracle backend with React testing Ui.</p>
    </header>
          {error?<div className="error">{error}</div>:null}
          <TransferForm onSubmit={handleSubmit} isSubmitting={loading} />
    {lastResult ? (
        <section className="panel">
            <h2>Latest Assessment</h2>
            <div className="resultGrid">
                <div>
                    <strong>Approval</strong>
                    <div className={`badge large ${approvalClass}`}>{lastResult.approval}</div> </div>
            
            
            <div>
                <strong>Risk Score</strong>
                <div>{lastResult.riskScore}</div>
            </div>
            <div>
                <strong>Activation Rules</strong>
                <ul>
                    {(lastResult.activationRules|| []).map((rule) =>(
                        <li key ={`${rule.ruleCode}-${rule.points}`}>
                            {rule.ruleCode} ({rule.points})
                        </li>
                    ))}
                </ul>
            </div>
            </div>
        </section>
    ):null}

    <section className="panel">
        <h2>Search Transfers</h2>
        <div className="grid compact">
            <label>
                Outcome 
                <select name="approval"value ={filters.approval} onChange={handleFilterChange}> 
                    <option value ="">All</option>
                    <option value="APPROVE">APPROVE</option>
                    <option value="REVIEW">REVIEW</option>
                    <option value="BLOCK">BLOCK</option>
                    </select>
                </label>


                <label>
                    Min Score 
                    <input type="number" name="riskMinimum" value ={filters.riskMinimum} onChange={handleFilterChange}/>

                </label>

                
                <label>
                    Max Score 
                    <input type="number" name="riskMaximum" value ={filters.riskMaximum} onChange={handleFilterChange}/>
                    
                </label>

                
                <label>
                    From 
                    <input type="datetime-local" name="from" value ={filters.from} onChange={handleFilterChange}/>
                    
                </label>
                <label>
                    To 
                    <input type="datetime-local" name="to" value ={filters.to} onChange={handleFilterChange}/>
                    
                </label>


                <label>
                    Card Token 
                    <input name="cardToken"  value ={filters.cardToken} onChange={handleFilterChange}/>
                    
                </label>

                <label>
                    Vendor Id 
                    <input name="vendorId"  value ={filters.vendorId} onChange={handleFilterChange}/>
                    
                </label>
                </div> 
                <button  type ="button" onClick={()=>{console.log("Run Search clicked"); runSearch();}} disabled={searchLoading}>
                    {searchLoading ? "Loading...": "Run Search"}
                  </button>         
        </section> 
        <TransferList items={transfers}/>     
</main>
);}