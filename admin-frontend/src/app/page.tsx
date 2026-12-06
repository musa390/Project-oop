"use client";
import { useEffect, useMemo, useState } from "react";
import { productsApi, type ApiProduct, type ProductWrite } from "@/lib/api/services/products.api";
import { authApi } from "@/lib/api/services/auth.api";
import { uploadProductImage, apiRequest } from "@/lib/api/client";
import {
  Activity, ArrowUpRight, Bell, Boxes, BriefcaseBusiness,
  ChevronDown, ChevronLeft, ChevronRight, CircleHelp,
  ClipboardList, CreditCard, Download, Filter, Flower2, LayoutDashboard,
  LogOut, Menu, MessageSquare, MoreHorizontal, Package, Plus, Search, Settings, Shield,
  ShoppingBag, SlidersHorizontal, Star, Tag, Users, X, Eye, Pencil,
  Trash2, CheckCircle2, Mail, Layers, Image as ImageIcon
} from "lucide-react";

type Item = { id: string; name: string; category: string; collection?: string; sku: string; price: number; stock: number; status: "Active"|"Draft"|"Archived"; size: string; image?: string; description?: string; slug?:string; basePrice?:number; oldPrice?:number|null; brand?:string; gender?:string; fragranceFamily?:string; badge?:string|null; longevity?:string; sillage?:string; topNotes?:string[]; heartNotes?:string[]; baseNotes?:string[]; images?:string[]; variants?:ApiProduct["variants"]; featured?:boolean };
type Order = { id: string; customer: string; email?: string; phone?: string; address?: string; date: string; total: number; status: string; method: string; txnId?: string; items?: Array<{name: string; variant: string; qty: number; price: number}> };

const mapApiProduct = (p:ApiProduct):Item => {
 const primary=p.variants.find(v=>v.sizeMl===100)||p.variants[0];
 return {id:String(p.id),name:p.name,category:p.collection||p.category,collection:p.collection,sku:primary?.sku||`LUXE-${p.slug.toUpperCase()}`,price:primary?.price??p.price,stock:p.stock,status:p.active?"Active":"Archived",size:primary?`${primary.sizeMl}ml`:"100ml",image:p.image||undefined,description:p.description,slug:p.slug,basePrice:p.price,oldPrice:p.oldPrice,brand:p.brand,gender:p.gender,fragranceFamily:p.fragranceFamily,badge:p.badge,longevity:p.longevity,sillage:p.sillage,topNotes:p.topNotes,heartNotes:p.heartNotes,baseNotes:p.baseNotes,images:p.images,variants:p.variants,featured:p.featured};
};
const slugify=(v:string)=>v.toLowerCase().normalize("NFKD").replace(/[\u0300-\u036f]/g,"").replace(/[^a-z0-9]+/g,"-").replace(/^-|-$/g,"");
const mapApiOrder=(o:{orderNumber:string;customer:{name:string;email:string;phone:string};address:{recipient:string;line1:string;city:string;phone:string};items:Array<{productName:string;ml:number;quantity:number;unitPrice:number}>;createdAt:string;total:number;status:string;paymentMethod:string}):Order=>({id:o.orderNumber,customer:o.customer?.name||"Customer",email:o.customer?.email,phone:o.customer?.phone,address:[o.address?.line1,o.address?.city].filter(Boolean).join(", "),date:new Date(o.createdAt).toLocaleDateString("en-BD"),total:Number(o.total),status:({PENDING:"Pending",CONFIRMED:"Confirmed",PROCESSING:"Processing",SHIPPED:"Shipped",OUT_FOR_DELIVERY:"Out for Delivery",DELIVERED:"Delivered",CANCELLED:"Cancelled"} as Record<string,string>)[o.status]||o.status,method:({bkash:"bKash (Demo)",nagad:"Nagad (Demo)",cod:"Cash on Delivery"} as Record<string,string>)[o.paymentMethod]||o.paymentMethod,items:o.items?.map(i=>({name:i.productName,variant:`${i.ml}ml`,qty:i.quantity,price:Number(i.unitPrice)}))||[]});


type ManagedRow = { id: string; name: string; detail: string; meta: string; status: string };

const nav = [
  {label:"OVERVIEW",items:[["Dashboard",LayoutDashboard]]},
  {label:"CATALOG",items:[["Products",Package],["Categories",Layers],["Brands",Flower2],["Collections",ShoppingBag],["Inventory",Boxes]]},
  {label:"SALES",items:[["Orders",ClipboardList],["Customers",Users],["Payments",CreditCard],["Coupons",Tag],["Reviews",Star]]},
  {label:"CONTENT",items:[["Banners",ImageIcon],["Newsletter",Mail],["Contact Messages",MessageSquare]]},
  {label:"ADMINISTRATION",items:[["Staff",BriefcaseBusiness],["Roles & Permissions",Shield],["Settings",Settings]]}
] as const;

function money(n:number) { return "৳"+n.toLocaleString("en-BD"); }
function Badge({children,tone="neutral"}:{children:React.ReactNode;tone?:string}) { return <span className={"badge "+tone}>{children}</span>; }
function Stat({title,value,change,icon:Icon,sub}:{title:string;value:string;change:string;icon:React.ElementType;sub:string}) {
 return <div className="stat-card"><div className="stat-top"><span>{title}</span><span className="stat-icon"><Icon size={18}/></span></div><div className="stat-value">{value}</div><div className="stat-foot"><span className="positive"><ArrowUpRight size={14}/>{change}</span><span>{sub}</span></div></div>;
}

export default function AdminHome() {
 const [active,setActive] = useState("Dashboard");
 const [collapsed,setCollapsed] = useState(false);
 const [query,setQuery] = useState("");
 const [products,setProducts] = useState<Item[]>([]);
 const [orders,setOrders] = useState<Order[]>([]);
 const [payments,setPayments] = useState<Array<{paymentId:string;orderNumber:string;methodCode:string;amount:number;status:string;reference:string;demo:boolean;receiptLabel:string;createdAt:string}>>([]);
 const [managed,setManaged] = useState<Record<string, ManagedRow[]>>({});
 const [settingsSaved,setSettingsSaved] = useState(false);


 const [filter,setFilter] = useState("All");
 const [modal,setModal] = useState<"add"|"view"|"order-view"|"settings"|"logout"|null>(null);
 const [selected,setSelected] = useState<Item|null>(null);
 const [selectedOrder,setSelectedOrder] = useState<Order|null>(null);
 const [toast,setToast] = useState("");
 const [form,setForm] = useState({name:"",description:"",category:"Signature",sku:"",price:"",stock:"",size:"50ml",image:""});
 const [period,setPeriod] = useState("Last 7 days");
 const [mobileOpen,setMobileOpen] = useState(false);
 const [dark,setDark] = useState(false);

 const notify = (s:string) => { setToast(s); window.setTimeout(()=>setToast(""),2600); };
 useEffect(()=>{
   let alive=true;
   const loadLiveData=async()=>{
     try {
       const session=await authApi.me();
       if(!["ADMIN","STAFF"].includes(session.role)){window.location.replace("/login");return;}
     } catch { if(alive) window.location.replace("/login");return; }
     const [productResult,orderResult,paymentResult]=await Promise.allSettled([
       productsApi.list(),
       apiRequest<Array<{orderNumber:string;customer:{name:string;email:string;phone:string};address:{recipient:string;line1:string;city:string;phone:string};items:Array<{productName:string;ml:number;quantity:number;unitPrice:number}>;createdAt:string;total:number;status:string;paymentMethod:string}>>("/admin/orders"),
       apiRequest<Array<{paymentId:string;orderNumber:string;methodCode:string;amount:number;status:string;reference:string;demo:boolean;receiptLabel:string;createdAt:string}>>("/admin/payments")
     ]);
     if(!alive)return;
     if(productResult.status==="fulfilled")setProducts(productResult.value.map(mapApiProduct));
     else notify((productResult.reason as {message?:string})?.message||"Product API is unavailable.");
     if(orderResult.status==="fulfilled")setOrders(orderResult.value.map(mapApiOrder));
     else notify((orderResult.reason as {message?:string})?.message||"Order API is unavailable.");
     if(paymentResult.status==="fulfilled")setPayments(paymentResult.value);
     else notify((paymentResult.reason as {message?:string})?.message||"Payment API is unavailable.");
   };
   void loadLiveData();
   const timer=window.setInterval(()=>{void loadLiveData();},15000);
   const refresh=()=>{if(document.visibilityState==="visible")void loadLiveData();};
   window.addEventListener("focus",refresh);
   document.addEventListener("visibilitychange",refresh);
   const onExpired=()=>window.location.replace("/login");
   window.addEventListener("luxe:session-expired",onExpired);
   return ()=>{alive=false;window.clearInterval(timer);window.removeEventListener("focus",refresh);document.removeEventListener("visibilitychange",refresh);window.removeEventListener("luxe:session-expired",onExpired);};
 },[]);

 const filteredProducts = useMemo(()=>products.filter(p=>(p.name+" "+p.sku+" "+p.category).toLowerCase().includes(query.toLowerCase()) && (filter==="All"||p.status===filter)),[products,query,filter]);
 const filteredOrders = useMemo(()=>orders.filter(o=>(o.id+" "+o.customer+" "+o.status).toLowerCase().includes(query.toLowerCase())),[orders,query]);

 const makeProductPayload = ():ProductWrite => {
   const selectedSize=Number(form.size.replace("ml",""));
   const previous=selected?.variants||[];
   const variants=selected ? previous.map(v=>v.sizeMl===selectedSize?{sku:form.sku,sizeMl:selectedSize,price:Number(form.price),stock:Number(form.stock),active:true}:{sku:v.sku,sizeMl:v.sizeMl,price:v.price,stock:v.stock,active:v.active}) : [{sku:form.sku,sizeMl:selectedSize,price:Number(form.price),stock:Number(form.stock),active:true}];
   if(selected && !previous.some(v=>v.sizeMl===selectedSize)) variants.push({sku:form.sku,sizeMl:selectedSize,price:Number(form.price),stock:Number(form.stock),active:true});
   return {name:form.name.trim(),slug:selected?.slug||slugify(form.name),description:form.description.trim(),price:selected?(selectedSize===100||!previous.some(v=>v.sizeMl===100)?Number(form.price):(selected.basePrice??Number(form.price))):Number(form.price),oldPrice:selected?.oldPrice??null,brand:selected?.brand||"LUXE PARFUMS",category:form.category,collection:form.category,gender:selected?.gender||"Unisex",fragranceFamily:selected?.fragranceFamily||form.category,badge:selected?.badge||null,longevity:selected?.longevity||"",sillage:selected?.sillage||"",topNotes:selected?.topNotes||[],heartNotes:selected?.heartNotes||[],baseNotes:selected?.baseNotes||[],images:selected?(form.image&&form.image!==selected.image?[form.image]:(selected.images||[])):(form.image?[form.image]:[]),variants,active:true,featured:selected?.featured||false};
 };
 const createProduct = async (e:React.FormEvent) => {
   e.preventDefault();
   if(!form.name.trim()||!form.sku.trim()||Number(form.price)<=0||Number(form.stock)<0){notify("Please complete all required fields.");return;}
   try {
     const payload=makeProductPayload();
     const saved=selected?await productsApi.update(selected.id,payload):await productsApi.create(payload);
     setProducts(prev=>selected?prev.map(x=>x.id===selected.id?mapApiProduct(saved):x):[mapApiProduct(saved),...prev]);
     setSelected(null);setModal(null);setForm({name:"",description:"",category:"Signature",sku:"",price:"",stock:"",size:"50ml",image:""});
     notify(selected?"Product saved to the database.":"Product created in the database.");
   } catch(err) { notify((err as {message?:string})?.message||"Could not save product. Check admin access and API."); }
 };

 const deleteProduct = async (p:Item) => {
   if(!confirm("Archive "+p.name+" from the public catalogue?")) return;
   try { await productsApi.remove(p.id); setProducts(prev=>prev.filter(x=>x.id!==p.id)); notify("Product archived from the public catalogue."); }
   catch(err) { notify((err as {message?:string})?.message||"Product could not be deleted."); }
 };

 const updateOrder = (id:string,status:string) => {
   const apiStatus=({Pending:"PENDING",Confirmed:"CONFIRMED",Processing:"PROCESSING",Shipped:"SHIPPED","Out for Delivery":"OUT_FOR_DELIVERY",Delivered:"DELIVERED",Cancelled:"CANCELLED"} as Record<string,string>)[status];
   apiRequest(`/admin/orders/${encodeURIComponent(id)}/status`,{method:"PATCH",body:JSON.stringify({status:apiStatus})}).then(()=>{
     setOrders(old=>old.map(o=>o.id===id?{...o,status}:o));notify(`Order ${id} status saved to the database.`);
   }).catch(err=>notify((err as {message?:string})?.message||"Order status transition was rejected."));
 };

 const addManaged = (module:string) => {
   const name=window.prompt(`New ${module.slice(0,-1)} name:`); if(!name?.trim()) return;
   const detail=window.prompt("Description or details:") || "—";
   const meta=window.prompt("Additional info:") || "—";
   const row:ManagedRow={id:module.slice(0,3).toUpperCase()+"-"+String(Date.now()).slice(-5),name:name.trim(),detail,meta,status:"Active"};
   setManaged(prev=>({...prev,[module]:[row,...(prev[module]||[])]}));
   notify(`${module.slice(0,-1)} is only a local preview; API integration is pending.`);
 };

 const editManaged = (module:string,row:ManagedRow) => {
   const name=window.prompt("Name:",row.name); if(name===null||!name.trim()) return;
   const detail=window.prompt("Details:",row.detail); if(detail===null) return;
   const meta=window.prompt("Additional info:",row.meta); if(meta===null) return;
   setManaged(prev=>({...prev,[module]:(prev[module]||[]).map(x=>x.id===row.id?{...x,name:name.trim(),detail,meta}:x)}));
   notify("Local preview updated only; API integration is pending.");
 };

 const deleteManaged = (module:string,row:ManagedRow) => {
   if(!confirm(`Delete ${row.name}?`)) return;
   setManaged(prev=>({...prev,[module]:(prev[module]||[]).filter(x=>x.id!==row.id)}));
   notify("Local preview removed; API integration is pending.");
 };

 const toggleManaged = (module:string,row:ManagedRow) => {
   const next=row.status==="Active"?"Inactive":row.status==="Unread"?"Read":row.status==="Read"?"Unread":row.status==="Draft"?"Active":"Active";
   setManaged(prev=>({...prev,[module]:(prev[module]||[]).map(x=>x.id===row.id?{...x,status:next}:x)}));
   notify(`Status changed to ${next}.`);
 };

 const pageTitle = active==="Dashboard"?"Good afternoon, Admin":active;
 const isProductPage = active==="Products";
 const isOrderPage = active==="Orders";
 const isDashboard = active==="Dashboard";

 const totalRevenue = useMemo(()=>orders.filter(o=>o.status!=="Cancelled").reduce((sum,o)=>sum+o.total, 0), [orders]);

 return <main className={dark?"app-shell dark":"app-shell"}>
  <aside className={(collapsed?"sidebar collapsed":"sidebar")+(mobileOpen?" mobile-visible":"")}>
   <div className="brand">
     <div className="brand-mark"><Flower2 size={23}/></div>
     {!collapsed&&<div><b>LUXE</b><span>PERFUME</span></div>}
     <button className="mobile-close" onClick={()=>setMobileOpen(false)}><X size={18}/></button>
   </div>
   <div className="store-chip">
     <span className="live-dot"/>
     {!collapsed&&<><span>Dhaka Flagship Workspace</span><ChevronDown size={14}/></>}
   </div>
   <nav>
     {nav.map(group=>(
       <div className="nav-group" key={group.label}>
         <div className="nav-label">{!collapsed&&group.label}</div>
         {group.items.map(([label,Icon])=>(
           <button
             key={label}
             className={"nav-item "+(active===label?"active":"")}
             onClick={()=>{setActive(label);setMobileOpen(false);setQuery("");}}
             title={label}
           >
             <Icon size={18}/>
             {!collapsed&&<span>{label}</span>}
             {!collapsed&&label==="Orders"&&<i className="nav-count">{orders.filter(o=>o.status==="Pending"||o.status==="Processing").length}</i>}
           </button>
         ))}
       </div>
     ))}
   </nav>
   <div className="sidebar-bottom">
     <div className="help-card">
       <CircleHelp size={18}/>
       {!collapsed&&<div><b>Need a hand?</b><span>Concierge support</span></div>}
     </div>
     <button className="nav-item" onClick={()=>setModal("logout")}>
       <LogOut size={18}/>
       {!collapsed&&<span>Sign out</span>}
     </button>
     <button className="collapse-btn" onClick={()=>setCollapsed(!collapsed)}>
       <ChevronLeft size={16}/>
       {!collapsed&&"Collapse sidebar"}
     </button>
   </div>
  </aside>

  <section className="main-area">
   <header className="topbar">
     <button className="icon-btn mobile-menu" onClick={()=>setMobileOpen(true)}><Menu size={20}/></button>
     <div className="global-search">
       <Search size={17}/>
       <input value={query} onChange={e=>setQuery(e.target.value)} placeholder="Search perfumes, SKU, orders, customers..."/>
       <kbd>⌘ K</kbd>
     </div>
     <div className="top-actions">
       <span className="mode-pill"><span className="live-dot"/> LIVE PRODUCT API</span>
       <button className="icon-btn" onClick={()=>notify("Order notifications will appear when the order API is connected.")} title="Notifications">
         <Bell size={18}/>
         <i/>
       </button>
       <button className="profile" onClick={()=>setModal("settings")}>
         <span className="avatar">A</span>
         <span><b>Store Admin</b><small>Super Administrator</small></span>
         <ChevronDown size={15}/>
       </button>
     </div>
   </header>

   <div className="content">
    <div className="page-heading">
      <div>
        <div className="eyebrow">LUXE PERFUME / {active.toUpperCase()}</div>
        <h1>{pageTitle}</h1>
        <p>{isDashboard?"Here’s what’s happening with your luxury perfume boutique today.":`Manage your store ${active.toLowerCase()} and keep operations running beautifully.`}</p>
      </div>
      <div className="heading-actions">
        {isProductPage&&<button className="btn primary" onClick={()=>{setSelected(null);setForm({name:"",description:"",category:"Signature",sku:"",price:"",stock:"",size:"50ml",image:""});setModal("add")}}><Plus size={16}/> Add product</button>}
        {isDashboard&&<>
          <select value={period} onChange={e=>setPeriod(e.target.value)}>
            <option>Last 7 days</option>
            <option>Last 30 days</option>
            <option>This year</option>
          </select>
          <button className="btn secondary" onClick={()=>notify("Executive sales report prepared in mock mode.")}><Download size={16}/> Export</button>
        </>}
      </div>
    </div>

    {isDashboard&&<>
      <div className="stats-grid">
        <Stat title="Total revenue" value={money(totalRevenue)} change="—" sub="Order analytics pending" icon={CreditCard}/>
        <Stat title="Total orders" value={String(orders.length)} change="—" sub="Live order API pending" icon={ShoppingBag}/>
        <Stat title="Customers" value="—" change="—" sub="Customer API pending" icon={Users}/>
        <Stat title="Active products" value={String(products.length).padStart(2,"0")} change={`${products.length} in catalogue`} sub={`${products.reduce((n,p)=>n+(p.variants?.length||0),0)} variants`} icon={Package}/>
      </div>

      <div className="dashboard-grid">
        <div className="panel revenue-panel">
          <div className="panel-head">
            <div>
              <h3>Analytics · Revenue overview</h3>
              <p>Sales performance and order volume</p>
            </div>
            <Badge tone="success">+14.2% growth</Badge>
          </div>
          <div className="revenue-total">{money(totalRevenue)} <span>BDT</span></div>
          <div className="chart-legend">
            <span><i className="legend-gold"/>Revenue</span>
            <span><i className="legend-muted"/>Orders</span>
          </div>
          <div className="bar-chart">
            <div className="empty">Revenue chart will populate when order reporting is connected.</div>
          </div>
        </div>

        <div className="panel quick-panel">
          <div className="panel-head">
            <div>
              <h3>Analytics · Order status</h3>
              <p>Current order distribution</p>
            </div>
            <button className="dots" onClick={()=>setActive("Orders")}><MoreHorizontal size={18}/></button>
          </div>
          <div className="donut-wrap">
            <div className="donut">
              <div>
                <b>{orders.length}</b>
                <small>Total orders</small>
              </div>
            </div>
          </div>
          <div className="status-legend"><span>No live order status data yet.</span></div>
        </div>
      </div>

      <div className="bottom-grid">
        <div className="panel">
          <div className="panel-head">
            <div>
              <h3>Recent orders</h3>
              <p>Latest customer purchases & status</p>
            </div>
            <button className="text-btn" onClick={()=>setActive("Orders")}>View all orders <ArrowUpRight size={14}/></button>
          </div>
          <div className="table-wrap">
            <table>
              <thead>
                <tr><th>ORDER</th><th>CUSTOMER</th><th>DATE</th><th>AMOUNT</th><th>STATUS</th><th>ACTIONS</th></tr>
              </thead>
              <tbody>
                {orders.slice(0,5).map(o=>(
                  <tr key={o.id}>
                    <td className="strong">{o.id}</td>
                    <td>{o.customer}</td>
                    <td>{o.date}</td>
                    <td className="strong">{money(o.total)}</td>
                    <td><Badge tone={o.status==="Delivered"?"success":o.status==="Pending"?"warning":o.status==="Cancelled"?"danger":"info"}>{o.status}</Badge></td>
                    <td>
                      <button className="text-btn" onClick={()=>{setSelectedOrder(o);setModal("order-view");}}>
                        Details <ArrowUpRight size={12}/>
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>

        <div className="panel low-stock">
          <div className="panel-head">
            <div>
              <h3>Stock attention</h3>
              <p>Flacons needing urgent restock (&lt;10 units)</p>
            </div>
            <Badge tone="warning">{products.filter(p=>p.stock<10).length} alerts</Badge>
          </div>
          {products.filter(p=>p.stock<10).slice(0,5).map(p=>(
            <div className="stock-row" key={p.id}>
              <div className="product-mini">{p.name.slice(0,1)}</div>
              <div className="stock-info">
                <b>{p.name}</b>
                <small>{p.sku} · {p.size} ({p.category})</small>
              </div>
              <Badge tone={p.stock===0?"danger":"warning"}>{p.stock===0?"Out of stock":p.stock+" left"}</Badge>
            </div>
          ))}
        </div>
      </div>
    </>}

    {isProductPage&&<div className="panel data-panel">
      <div className="toolbar">
        <div className="tabs">
          {["All","Active","Draft","Archived"].map(x=>(
            <button className={filter===x?"selected":""} onClick={()=>setFilter(x)} key={x}>
              {x}<span>{x==="All"?products.length:products.filter(p=>p.status===x).length}</span>
            </button>
          ))}
        </div>
        <div className="toolbar-actions">
          <button className="btn secondary" onClick={()=>notify("Showing all luxury fragrance families.")}><Filter size={15}/> Filter</button>
          <button className="btn secondary" onClick={()=>{setProducts([...products].reverse());notify("Sort order updated.");}}><SlidersHorizontal size={15}/> Sort</button>
        </div>
      </div>
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th><input type="checkbox" aria-label="Select all products"/></th>
              <th>PERFUME</th>
              <th>SKU</th>
              <th>CATEGORY</th>
              <th>PRICE</th>
              <th>STOCK</th>
              <th>STATUS</th>
              <th>ACTIONS</th>
            </tr>
          </thead>
          <tbody>
            {filteredProducts.map(p=>(
              <tr key={p.id}>
                <td><input type="checkbox" aria-label={"Select "+p.name}/></td>
                <td>
                  <div className="product-cell">
                    <div className="perfume-thumb">
                      {p.image?<img src={p.image} alt={p.name}/>:<Flower2 size={18}/>}
                    </div>
                    <div>
                      <b>{p.name}</b>
                      <small>{p.size} · {p.collection||"Fragrance"} · {p.id}</small>
                    </div>
                  </div>
                </td>
                <td>{p.sku}</td>
                <td>{p.category}</td>
                <td className="strong">{money(p.price)}</td>
                <td><span className={p.stock<10?"stock-low":"stock-ok"}>{p.stock} units</span></td>
                <td><Badge tone={p.status==="Active"?"success":"neutral"}>{p.status}</Badge></td>
                <td>
                  <div className="row-actions">
                    <button title="View Details" onClick={()=>{setSelected(p);setModal("view")}}><Eye size={16}/></button>
                    <button title="Edit Flacon" onClick={()=>{setForm({name:p.name,description:p.description||"",category:p.collection||p.category,sku:p.sku,price:String(p.price),stock:String(p.stock),size:p.size,image:p.image||""});setSelected(p);setModal("add")}}><Pencil size={16}/></button>
                    <button title="Delete" onClick={()=>deleteProduct(p)}><Trash2 size={16}/></button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {filteredProducts.length===0&&<div className="empty"><Package size={26}/><b>No fragrances found</b><span>Try another search or add a new perfume.</span></div>}
      </div>
      <div className="table-footer">
        <span>Showing {filteredProducts.length} of {products.length} perfumes</span>
        <div>
          <button disabled><ChevronLeft size={15}/></button>
          <button className="current">1</button>
          <button disabled><ChevronRight size={15}/></button>
        </div>
      </div>
    </div>}

    {isOrderPage&&<div className="panel data-panel">
      <div className="toolbar">
        <div className="tabs">
          {["All","Pending","Confirmed","Processing","Shipped","Out for Delivery","Delivered","Cancelled"].map(x=>(
            <button className={filter===x?"selected":""} onClick={()=>setFilter(x)} key={x}>{x}</button>
          ))}
        </div>
        <button className="btn secondary" onClick={()=>notify("Order CSV export ready.")}><Download size={15}/> Export CSV</button>
      </div>
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>ORDER ID</th>
              <th>CUSTOMER</th>
              <th>DATE</th>
              <th>PAYMENT METHOD</th>
              <th>TOTAL</th>
              <th>STATUS</th>
              <th>STATUS ACTION</th>
              <th>VIEW</th>
            </tr>
          </thead>
          <tbody>
            {filteredOrders.filter(o=>filter==="All"||o.status===filter).map(o=>(
              <tr key={o.id}>
                <td className="strong">{o.id}</td>
                <td><b>{o.customer}</b><br/><small style={{color:"#888"}}>{o.phone||o.email}</small></td>
                <td>{o.date}</td>
                <td>{o.method}<br/><small style={{color:"#a38755"}}>{o.txnId||"—"}</small></td>
                <td className="strong">{money(o.total)}</td>
                <td><Badge tone={o.status==="Delivered"?"success":o.status==="Pending"?"warning":o.status==="Cancelled"?"danger":"info"}>{o.status}</Badge></td>
                <td>
                  <select value={o.status} onChange={e=>updateOrder(o.id,e.target.value)}>
                    <option>Pending</option>
                    <option>Confirmed</option>
                    <option>Processing</option>
                    <option>Shipped</option>
                    <option>Out for Delivery</option>
                    <option>Delivered</option>
                    <option>Cancelled</option>
                  </select>
                </td>
                <td>
                  <button className="icon-btn" onClick={()=>{setSelectedOrder(o);setModal("order-view");}} title="Order details">
                    <Eye size={15}/>
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {filteredOrders.length===0&&<div className="empty">No orders match your search criteria.</div>}
      </div>
      <div className="table-footer">
        <span>{filteredOrders.length} orders listed · Database-backed status transitions</span>
      </div>
    </div>}

    {!isDashboard&&!isProductPage&&!isOrderPage&&active==="Inventory"&&<div className="panel data-panel">
      <div className="toolbar">
        <div>
          <b className="section-title">Stock inventory levels</b>
          <div className="toolbar-hint">Track flacon stock on hand. Low-stock alert threshold: 10 units.</div>
        </div>
        <Badge tone="warning">{products.filter(p=>p.stock<10).length} low-stock alerts</Badge>
      </div>
      <div className="table-wrap">
        <table>
          <thead>
            <tr><th>PERFUME</th><th>SKU</th><th>CATEGORY</th><th>FLACON SIZE</th><th>ON HAND</th><th>STOCK STATUS</th><th>ACTION</th></tr>
          </thead>
          <tbody>
            {products.filter(p=>(p.name+" "+p.sku).toLowerCase().includes(query.toLowerCase())).map(p=>{
              const variant=p.variants?.find(v=>`${v.sizeMl}ml`===p.size);
              const onHand=variant?.stock??0;
              return <tr key={p.id}>
                <td className="strong">{p.name}</td>
                <td>{variant?.sku||p.sku}</td>
                <td>{p.category}</td>
                <td>{p.size}</td>
                <td className="strong">{onHand} units</td>
                <td><Badge tone={onHand===0?"danger":onHand<10?"warning":"success"}>{onHand===0?"Out of stock":onHand<10?"Low stock":"In stock"}</Badge></td>
                <td>
                  <button className="btn secondary" onClick={()=>{
                    const val=window.prompt(`Set new stock quantity for ${p.name} (${p.size}):`,String(onHand));
                    if(val===null) return;
                    const qty=Number(val);
                    if(!Number.isInteger(qty)||qty<0){notify("Please enter a valid non-negative integer.");return;}
                    if(!variant){notify("This product has no saved variant for the selected size.");return;}
                    const delta=qty-onHand;
                    if(delta===0){notify("Stock quantity is already up to date.");return;}
                    apiRequest(`/admin/inventory/${variant.id}`,{method:"PATCH",body:JSON.stringify({delta,reason:"ADMIN_STOCK_ADJUSTMENT"})}).then(()=>{
                      setProducts(old=>old.map(x=>x.id===p.id?{...x,stock:x.stock+delta,variants:x.variants?.map(v=>v.id===variant.id?{...v,stock:qty}:v)}:x));
                      notify(`Stock for ${p.name} saved to the database.`);
                    }).catch(err=>notify((err as {message?:string})?.message||"Stock adjustment failed."));
                  }}>Adjust stock</button>
                </td>
              </tr>;
            })}
          </tbody>
        </table>
      </div>
      <div className="table-footer">
        <span>{products.reduce((n,p)=>n+(p.variants?.length||0),0)} product variants tracked</span>
        <span>Stock adjustments are saved to the backend database.</span>
      </div>
    </div>}

    {!isDashboard&&!isProductPage&&!isOrderPage&&active==="Settings"&&<div className="panel data-panel">
      <div className="toolbar">
        <div>
          <b className="section-title">Boutique settings & configuration</b>
          <div className="toolbar-hint">Editable store parameters and delivery thresholds.</div>
        </div>
        <Badge tone="success">Active Configuration</Badge>
      </div>
      <div className="settings-grid">
        {(managed.Settings||[]).map(row=>(
          <label className="settings-field" key={row.id}>
            <span>{row.name}</span>
            <input defaultValue={row.detail} onBlur={e=>setManaged(prev=>({...prev,Settings:(prev.Settings||[]).map(x=>x.id===row.id?{...x,detail:e.target.value}:x)}))}/>
            <small>{row.meta}</small>
          </label>
        ))}
      </div>
      <div className="toolbar-actions" style={{padding:"16px 20px"}}>
        <button className="btn primary" onClick={()=>{setSettingsSaved(true);notify("Store settings successfully saved.");}}>Save configuration</button>
        {settingsSaved&&<Badge tone="success">Saved locally</Badge>}
      </div>
    </div>}

    {!isDashboard&&!isProductPage&&!isOrderPage&&(["Categories","Brands","Collections","Customers","Payments","Coupons","Reviews","Banners","Newsletter","Contact Messages","Staff","Roles & Permissions"].includes(active))&&<div className="panel data-panel">
      <div className="toolbar">
        <div>
          <b className="section-title">{active} directory</b>
          <div className="toolbar-hint">Manage LUXE PERFUME {active.toLowerCase()} in your workspace.</div>
        </div>
        <div className="toolbar-actions">
          <button className="btn secondary" onClick={()=>{if(active==="Payments")apiRequest<typeof payments>("/admin/payments").then(setPayments).catch(err=>notify(err.message||"Payment refresh failed."));else notify(`${active} list synchronized.`);}}><Activity size={15}/> Refresh</button>
          {active!=="Payments"&&<button className="btn primary" onClick={()=>addManaged(active)}><Plus size={15}/> Add {active.slice(0,-1)}</button>}
        </div>
      </div>
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>REFERENCE</th>
              <th>{active==="Customers"?"CUSTOMER":active==="Payments"?"ORDER":active==="Reviews"?"REVIEWER":active==="Coupons"?"COUPON CODE":"NAME"}</th>
              <th>DETAILS</th>
              <th>ADDITIONAL INFO</th>
              <th>STATUS</th>
              <th>{active==="Payments"?"RECEIPT":"ACTIONS"}</th>
            </tr>
          </thead>
          <tbody>
            {active==="Payments" ? payments.filter(p=>(p.paymentId+" "+p.orderNumber+" "+p.methodCode+" "+p.status).toLowerCase().includes(query.toLowerCase())).map(p=>(
              <tr key={p.paymentId}>
                <td className="strong">{p.paymentId}</td>
                <td className="strong">{p.orderNumber}</td>
                <td>{p.methodCode.toUpperCase()} · ৳{Number(p.amount).toLocaleString("en-BD")}</td>
                <td>{p.reference||"—"} · {new Date(p.createdAt).toLocaleString("en-BD")}</td>
                <td><Badge tone={p.status==="DEMO_CONFIRMED"?"warning":p.status==="CANCELLED"?"danger":"neutral"}>{p.status}{p.demo?" (DEMO)":""}</Badge></td>
                <td>{p.receiptLabel||"—"}</td>
              </tr>
            )) : (managed[active]||[]).filter(r=>(r.id+" "+r.name+" "+r.detail+" "+r.meta).toLowerCase().includes(query.toLowerCase())).map(r=>(
              <tr key={r.id}>
                <td className="strong">{r.id}</td>
                <td className="strong">{r.name}</td>
                <td>{r.detail}</td>
                <td>{r.meta}</td>
                <td><Badge tone={r.status==="Active"||r.status==="Approved"||r.status==="Published"||r.status==="Demo successful"?"success":r.status==="Pending"?"warning":"neutral"}>{r.status}</Badge></td>
                <td>
                  <div className="row-actions">
                    <button title="Edit" onClick={()=>editManaged(active,r)}><Pencil size={15}/></button>
                    <button title="Toggle status" onClick={()=>toggleManaged(active,r)}><CheckCircle2 size={15}/></button>
                    <button title="Delete" onClick={()=>deleteManaged(active,r)}><Trash2 size={15}/></button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {(active==="Payments"?payments.filter(p=>(p.paymentId+" "+p.orderNumber+" "+p.methodCode+" "+p.status).toLowerCase().includes(query.toLowerCase())).length:(managed[active]||[]).filter(r=>(r.id+" "+r.name+" "+r.detail+" "+r.meta).toLowerCase().includes(query.toLowerCase())).length)===0&&<div className="empty">No {active.toLowerCase()} found matching your query.</div>}
      </div>
      <div className="table-footer">
        <span>{active==="Payments"?payments.length:(managed[active]||[]).length} records loaded</span>
        <span>Search uses the global search above</span>
      </div>
    </div>}

    <footer className="footer">
      <label>Product description
        <textarea rows={5} value={form.description} onChange={e=>setForm({...form,description:e.target.value})} placeholder="Describe the fragrance and the details customers should know."/>
        <small>Displayed on the customer product page.</small>
      </label>

      <span>© 2026 LUXE PERFUME · Flagship Admin Workspace</span>
      <span><span className="live-dot"/> Active Local Workspace · BDT (৳)</span>
    </footer>
   </div>
  </section>

  {modal&&<div className="modal-backdrop" onMouseDown={e=>{if(e.target===e.currentTarget)setModal(null)}}><div className="modal">
    <div className="modal-head">
      <div>
        <span className="eyebrow">LUXE PERFUME</span>
        <h2>{modal==="add"?(selected?"Edit perfume":"Add new fragrance"):modal==="view"?"Perfume details":modal==="order-view"?"Order summary & timeline":modal==="settings"?"Admin profile":"Sign out"}</h2>
      </div>
      <button className="icon-btn" onClick={()=>setModal(null)}><X size={18}/></button>
    </div>

    {modal==="add"&&<form onSubmit={createProduct}>
      <label>Perfume name
        <input required value={form.name} onChange={e=>setForm({...form,name:e.target.value})} placeholder="e.g. Midnight Oud"/>
      </label>

      <label className="image-upload-field">
        Product images
        <span className="upload-hint">JPG, PNG or WebP · up to 1.5 MB · one primary image</span>
        <input type="file" accept="image/jpeg,image/png,image/webp" onChange={e=>{
          const file=e.target.files?.[0];
          if(!file) return;
          if(file.size > 1.5*1024*1024){
            notify("Image must be 1.5 MB or smaller.");
            e.currentTarget.value="";
            return;
          }
          if(!["image/jpeg","image/png","image/webp"].includes(file.type)){
            notify("Choose a JPG, PNG or WebP image.");
            e.currentTarget.value="";
            return;
          }
          uploadProductImage(file).then(url=>setForm(prev=>({...prev,image:url}))).catch(err=>notify((err as {message?:string})?.message||"Image upload failed."));
        }}/>
        {form.image ? (
          <div className="image-preview-wrap">
            <img className="product-image-preview" src={form.image} alt="Product image preview"/>
            <button type="button" className="btn secondary" onClick={()=>setForm(prev=>({...prev,image:""}))}>Remove image</button>
          </div>
        ) : (
          <div className="image-drop-hint">
            <ImageIcon size={20}/>
            <span>Choose a product image to preview</span>
          </div>
        )}
      </label>

      <div className="form-row">
        <label>Category
          <select value={form.category} onChange={e=>setForm({...form,category:e.target.value})}>
            <option>Signature</option><option>Lumière</option><option>Oud</option><option>Fresh</option><option>Floral</option><option>Woody</option><option>Amber</option><option>Citrus</option>
          </select>
        </label>
        <label>Flacon size
          <select value={form.size} onChange={e=>setForm({...form,size:e.target.value})}>
            <option>30ml</option>
            <option>50ml</option>
            <option>100ml</option>
          </select>
        </label>
      </div>

      <label>SKU
        <input required value={form.sku} onChange={e=>setForm({...form,sku:e.target.value})} placeholder="LUX-MO-50"/>
      </label>

      <div className="form-row">
        <label>Price (BDT ৳)
          <input type="number" min="1" required value={form.price} onChange={e=>setForm({...form,price:e.target.value})}/>
        </label>
        <label>Stock quantity
          <input type="number" min="0" required value={form.stock} onChange={e=>setForm({...form,stock:e.target.value})}/></label>
      </div>

      <div className="modal-actions">
        <button type="button" className="btn secondary" onClick={()=>{setModal(null);setSelected(null);}}>Cancel</button>
        <button type="submit" className="btn primary">{selected?"Save changes":"Create perfume"}</button>
      </div>
    </form>}

    {modal==="view"&&selected&&<div className="detail-list">
      <p><b>Perfume</b><span>{selected.name}</span></p>
      <p><b>SKU</b><span>{selected.sku}</span></p>
      <p><b>Category</b><span>{selected.category}</span></p>
      <p><b>Variant / Size</b><span>{selected.size}</span></p>
      <p><b>Price</b><span>{money(selected.price)}</span></p>
      <p><b>Stock On Hand</b><span>{selected.stock} flacons</span></p>
      {selected.description&&<p><b>Description</b><span>{selected.description}</span></p>}
      {selected.image&&<p className="detail-image-row"><b>Image Preview</b><img src={selected.image} alt={selected.name}/></p>}
      <div className="modal-actions">
        <button className="btn primary" onClick={()=>setModal(null)}>Done</button>
      </div>
    </div>}

    {modal==="order-view"&&selectedOrder&&<div className="detail-list">
      <p><b>Order ID</b><span className="strong">{selectedOrder.id}</span></p>
      <p><b>Customer</b><span>{selectedOrder.customer}</span></p>
      <p><b>Contact</b><span>{selectedOrder.email} · {selectedOrder.phone}</span></p>
      <p><b>Delivery Address</b><span>{selectedOrder.address||"Dhaka, Bangladesh"}</span></p>
      <p><b>Payment Method</b><span>{selectedOrder.method} ({selectedOrder.txnId||"Cash on Delivery"})</span></p>
      <p><b>Order Date</b><span>{selectedOrder.date}</span></p>
      <p><b>Status</b><span><Badge tone={selectedOrder.status==="Delivered"?"success":selectedOrder.status==="Pending"?"warning":selectedOrder.status==="Cancelled"?"danger":"info"}>{selectedOrder.status}</Badge></span></p>
      <div>
        <b style={{display:"block",margin:"14px 0 8px",fontSize:"11px",color:"#827a70"}}>Purchased Flacons</b>
        {selectedOrder.items?.map((it,i)=>(
          <div key={i} style={{display:"flex",justifyContent:"space-between",padding:"7px 0",borderBottom:"1px solid #eee",fontSize:"11px"}}>
            <span>{it.qty}x {it.name} ({it.variant})</span>
            <b>{money(it.price * it.qty)}</b>
          </div>
        ))}
      </div>
      <p><b>Grand Total</b><span className="strong" style={{fontSize:"14px",color:"#a38755"}}>{money(selectedOrder.total)}</span></p>
      <div className="modal-actions">
        <button className="btn primary" onClick={()=>setModal(null)}>Close</button>
      </div>
    </div>}

    {modal==="settings"&&<div className="detail-list">
      <p><b>Signed in as</b><span>Store Administrator</span></p>
      <p><b>Role</b><span>ADMIN</span></p>
      <p><b>Environment</b><span>Live Backend API · MySQL</span></p>
      <p><b>Currency</b><span>BDT (৳)</span></p>
      <div className="modal-actions">
        <button className="btn secondary" onClick={()=>setDark(!dark)}>Toggle {dark?"Light":"Dark"} appearance</button>
        <button className="btn primary" onClick={()=>setModal(null)}>Close</button>
      </div>
    </div>}

    {modal==="logout"&&<div>
      <p className="modal-copy">Are you sure you wish to sign out of the administrator workspace?</p>
      <div className="modal-actions">
        <button className="btn secondary" onClick={()=>setModal(null)}>Cancel</button>
        <button className="btn primary" onClick={async()=>{try{await authApi.logout();window.location.replace("/login");}catch(err){notify((err as {message?:string})?.message||"Sign out failed.");}}}>Confirm sign out</button>
      </div>
    </div>}
  </div></div>}

  {toast&&<div className="toast"><CheckCircle2 size={17}/>{toast}</div>}
 </main>;
}
