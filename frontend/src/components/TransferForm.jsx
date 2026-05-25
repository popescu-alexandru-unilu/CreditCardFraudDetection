import React, {useState} from  "react";
 const Initial_Form = {
 city: "", merchant: "",amount: "",zip:"",lat: "",street: "", state:"",firstName:"", lastName:"",job:"",transNum:"",unixTime:"",merchLat:"",merchLong:"",dob:"",cityPop:"", gender:"",category:"",creditCardNum:"",longitude:"", transDateTransTime:"",
};
const basicField=[
    {name : "transDateTransTime", label:"Date&Time", type: "datetime-local"},
    {name : "merchant", label:"Merchant", },
    {name : "category", label:"Category"},
    {name : "amount", label:"Amount", type: "number"},
    {name : "transNum", label:"Transaction #"},
    {name : "gender", label:"Gender"},
    {name : "job", label:"Job"},
    {name : "dob", label:"Date of Birth", type: "date"},
    {name : "city", label:"City"},
    {name : "state", label:"State"},
    {name : "zip", label:"Zip"},
    
]
const advanceField=[
    {name : "creditCardNum", label:"Card Number"},
    {name : "firstName", label:"First Name"},
    {name : "lastName", label:"Last Name"},
    {name : "street", label:"Street"},
    {name : "lat", label:"Latitude"},
    {name : "longitude", label:"Longitude",type: "number" },
    {name : "cityPop", label:"City Population", type: "number" },
    {name : "merchLat", label:"Merchant Latitude" ,type: "number" },
    {name : "merchLong", label:"Merchant Longitude", type: "number" },
    {name : "unixTime", label:"Unix Time", type: "number" },
]
export default function TransferForm({onSubmit, isSubmitting}){
    const[form,setForm]=useState(Initial_Form);
    const[showAdvanced,setShowAdvanced]=useState(false);
    function handleChange(e){
       const{name,value}=e.target;
       const extra=name==="transDateTransTime"?{unixTime:value?String(Math.floor(new Date(value).getTime()/1000)):""}:{};
        setForm({...form, [name]:value, ...extra});
    }
    function handleSubmit(e){
        e.preventDefault();
        
        onSubmit({
            ...form,
            transDateTransTime:form.transDateTransTime? new Date(form.transDateTransTime).getTime():""});

        
    }
    function renderFields(fields){
        return fields.map((f)=>(
            <label key={f.name}>
                {f.label}
                <input
                  name={f.name}
                  value={form[f.name]}
                  type={f.type||"text"}
                  onChange={handleChange}
                  disabled={isSubmitting}
                  />
                  </label>
        ));
    }

    
    return(
        <section className="panel">
            <h2>Submit Transaction</h2>
            
        <form onSubmit={handleSubmit}>
        <div className="grid"> {renderFields(basicField)} </div>
            

              <button type="button" onClick={() => setShowAdvanced(!showAdvanced)}>
                {showAdvanced ? "Hide":"Show"}
              </button>
                {showAdvanced&&<div className="grid compact ">{renderFields(advanceField)}</div>}
            <button type ="submit" disabled={isSubmitting}>
                {isSubmitting? " Processing..." :"Assess Transfer"}

            </button>
            </form>
            </section>

            
        

    );
}