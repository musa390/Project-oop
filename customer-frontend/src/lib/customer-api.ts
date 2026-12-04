const base=process.env.NEXT_PUBLIC_API_BASE_URL||"http://localhost:8080/api/v1";
async function csrfToken(){const response=await fetch(`${base}/auth/csrf`,{credentials:"include",cache:"no-store"});if(!response.ok)throw new Error("Could not initialize a secure session.");return (await response.json()).token as string;}
export async function customerApi<T>(path:string,init:RequestInit={}){
 const method=(init.method||"GET").toUpperCase();const headers=new Headers(init.headers);const isForm=typeof FormData!=="undefined"&&init.body instanceof FormData;
 if(init.body!==undefined&&!isForm&&!headers.has("Content-Type"))headers.set("Content-Type","application/json");
 if(!["GET","HEAD","OPTIONS"].includes(method))headers.set("X-XSRF-TOKEN",await csrfToken());
 const url=`${base}${path.startsWith("/")?path:`/${path}`}`;
 const send=()=>fetch(url,{...init,method,headers,credentials:"include",cache:"no-store"});
 let response=await send();
 if(response.status===401&&! ["/auth/login","/auth/register","/auth/refresh","/auth/logout","/auth/csrf"].includes(path)){
  try{const token=await csrfToken();const refreshed=await fetch(`${base}/auth/refresh`,{method:"POST",headers:{"X-XSRF-TOKEN":token},credentials:"include",cache:"no-store"});if(refreshed.ok)response=await send();}catch{/* return the original authorization error */}
 }
 if(response.status===204)return undefined as T;
 const body=await response.json().catch(()=>({}));
 if(!response.ok)throw new Error(body.message||body.error||`Request failed (${response.status})`);
 return (body.data??body) as T;
}
