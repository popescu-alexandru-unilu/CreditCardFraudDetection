import React, {useState} from  "react";
const Initial_Form = {
    externalRef: "",
    cardToken: "",
    amount: "",
    currency:"EUR",
    vendorId: "",
    vendorCountry: "RO",
    customerId: "",
    ipAddress: "",
    transferTime: "",

};
function buildPayLoad(form){
    return {
        externalRef: form.externalRef.trim(),
        cardToken: form.cardToken.trim(),
        amount:Number(form.amount),
        currency: form.currency.trim().toUpperCase(),
        vendorId: form.vendorId.trim(),
        vendorCountry: form.vendorCountry.trim().toUpperCase(),
        customerId: form.customerId.trim(),
        ipAddress: form.ipAddress.trim(),
        transferTime: form.transferTime,

    };
}
export default function TransferForm({onSubmit, isSubmitting}){
    const[form,setForm]=useState(Initial_Form);
    function handleChange(e){
        const{name,value} = e.target;
        setForm((prev) => ({...prev,[name]:value}));
    }
    function handleSubmit(e){
        e.preventDefault();
        const payload =buildPayLoad(form);
        onSubmit(payload)
    }
    const disabled = Boolean(isSubmitting);
    return(
        <section className="panel">
            <h2>Submit Transaction</h2>
            
        <form className="grid" onSubmit={handleSubmit}>
            <label>
                External Ref
            <input  
             name="externalRef"
             value ={form.externalRef}
             onChange={handleChange}
             disabled={disabled}
             required
             />    
            </label> 

            <label>
                Card Token 
                <input 
                    name="cardToken"
                    value={form.cardToken}
                    onChange={handleChange}
                    disabled={disabled}
                    required
                    />
            </label>  

            <label>
                Amount 
                <input 
                name="amount"
                type ="number"
                step="0.01"
                min="0.01"
                value={form.amount}
                onChange={handleChange}
                disabled={disabled}
                required
                />
            </label>  

            <label>
                Currency 
                <input 
                name="currency"
                maxLength ={3}
                
            
                value={form.currency}
                onChange={handleChange}
                disabled={disabled}
                required
                />
            </label>  

                 <label>
                Vendor Id 
                <input 
                name="vendorId"
            
                value={form.vendorId}
                onChange={handleChange}
                disabled={disabled}
                required
                />
            </label>  


                <label>
                Vendor Country
                <input 
                name="vendorCountry"
            
                value={form.vendorCountry}
                onChange={handleChange}
                disabled={disabled}
                required
                />
            </label>  

                <label>
                Customer Id 
                <input 
                name="customerId"
            
                value={form.customerId}
                onChange={handleChange}
                disabled={disabled}
                required
                />
            </label>  

                <label>
                Ip Address 
                <input 
                name="ipAddress"
            
                value={form.ipAddress}
                onChange={handleChange}
                disabled={disabled}
                required
                />
            </label>  

                <label>
                Transfer Time 
                <input 
                name="transferTime"
                type="datetime-local"
                value={form.transferTime}
                onChange={handleChange}
                disabled={disabled}
                required
                />
            </label>  

            <button type ="submit" disabled={disabled}>
                {isSubmitting? " Processing..." :"Assess Transfer"}

            </button>
            </form>
            </section>

            
        

    );
}