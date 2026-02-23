const BASE_URL = 
import.meta.env.VITE_API_BASE_URL ||
"http://localhost:8080/fraud-detection-backend/api";

async function apiRequest(path, options){
    const url=BASE_URL+path;
    const response = await fetch(url, {
        method: options?.method||"GET",
        headers:{
            "Content-Type": "application/json",
            ...(options?.headers || {}),
        },
        body: options?.body,
    });
    //if backend returns an error, try to read a message from JSON
    if ( !response.ok){
        let errorMessage= `Request failed (${response.status})`;

        try{
            const data = await response.json();
            errorMessage= data.details || data.message || errorMessage;

        }catch(e){
            //not Json we keep thedefault message
        }
        throw new Error(errorMessage);
    } 
    //some endpoints may return No content error
    if (response.status === 204)return null;
    return response.json();
}
function buildQueryString(filters){
    const params =new URLSearchParams();
    Object.keys(filters ||{}).forEach((key) => {
        const value = filters[key]
        if ( value !== undefined && value !== null && value !== "" ){
            params.append(key,String(value));
        }
    });

    const qs = params.toString();
    return qs ? `?${qs}`: "";
}
export function submitTransfer(payload){
    return apiRequest("/transfer",{
        method: "POST",
        body: JSON.stringify(payload),
    });
}
export function searchTransfer(filters){
    const query = buildQueryString(filters);
    return apiRequest(`/transfer${query}`);

}
