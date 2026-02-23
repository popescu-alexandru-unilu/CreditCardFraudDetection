import React from "react";
function getAssessment(transfer){
    return transfer.approval;
}
function getRuleCodes(transfer){
    const list=transfer.rules||transfer.activationRules||[];
    const codes= list.map((r)=> r.ruleCode).filter(Boolean);
    return codes.length ? codes.join(", ") : "-";

}
export default function TransferList({ items = []}){
    return ( 
        <section className="panel">
            <h2>Transfer Records</h2>
            {items.length === 0?(
                <p>
                    No transfers found for selected filters.
                </p>
            ) : (
                <div className="tableWrap">
                    <table>
                        <thead>
                            <tr>
                                <th>Id</th>
                                <th>ExternalRef</th>
                                <th>Amount</th>
                                <th>Approval</th>
                                <th>Risk Score</th>
                                <th>Activation Rules</th>
                            </tr>
                        </thead>

                        <tbody>
                            {items.map((transfer)=>{
                                const approval=getAssessment(transfer);
                                const badgeClass = approval !== "-" ? approval.toLowerCase(): "";

                                return (
                                    <tr key ={transfer.id}>
                                        <td>{transfer.id}</td>
                                        <td>{transfer.externalRef} </td>
                                        <td>{transfer.amount}{transfer.currency}</td>
                                        <td>
                                            <span className={`badge ${badgeClass}`}>{approval}</span>
                                        </td>
                                        <td>{transfer.riskScore}</td>
                                        <td>{getRuleCodes(transfer)}</td>
                                    </tr>
                                );
                            })}
                        </tbody>
                    </table>
                </div>
            )}
        </section>
    );
    
}