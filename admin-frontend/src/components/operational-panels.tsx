"use client";

import { useEffect, useState } from "react";
import { CheckCircle2, Eye, Pencil, Plus, RefreshCw, Trash2, X } from "lucide-react";
import {
  resourcesApi,
  type Banner,
  type ContactMessage,
  type CustomerSummary,
  type StaffMember,
  type StoreSettings,
} from "@/lib/api/services/resources.api";

type Props = { active: string; query: string; notify: (message: string) => void };
type PanelProps = Pick<Props, "query" | "notify">;
type NotifyProps = Pick<Props, "notify">;

const errorMessage = (error: unknown) => error instanceof Error ? error.message : "The request could not be completed.";
const dateLabel = (value: string | null) => value ? new Date(value).toLocaleString() : "No schedule";
const money = (value: number, symbol = "৳") => `${symbol}${Number(value).toLocaleString("en-BD")}`;

export default function OperationalPanel({ active, query, notify }: Props) {
  if (active === "Customers") return <CustomersPanel query={query} notify={notify} />;
  if (active === "Staff") return <StaffPanel notify={notify} />;
  if (active === "Banners") return <BannersPanel notify={notify} />;
  if (active === "Settings") return <SettingsPanel notify={notify} />;
  if (active === "Contact Messages") return <MessagesPanel query={query} notify={notify} />;
  return null;
}

function CustomersPanel({ query, notify }: PanelProps) {
  const [customers, setCustomers] = useState<CustomerSummary[]>([]);
  const [total, setTotal] = useState(0);
  const [page, setPage] = useState(1);
  const [refreshKey, setRefreshKey] = useState(0);
  const [selected, setSelected] = useState<Awaited<ReturnType<typeof resourcesApi.customers.get>> | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    setLoading(true);
    resourcesApi.customers.list(page, 20, query).then((result) => {
      if (!active) return;
      setCustomers(result.items);
      setTotal(result.total);
      setError("");
    }).catch((reason: unknown) => {
      if (active) setError(errorMessage(reason));
    }).finally(() => {
      if (active) setLoading(false);
    });
    return () => { active = false; };
  }, [page, query, refreshKey]);

  useEffect(() => setPage(1), [query]);

  async function showCustomer(id: number) {
    try {
      setSelected(await resourcesApi.customers.get(id));
    } catch (reason) {
      notify(errorMessage(reason));
    }
  }

  const pageCount = Math.max(1, Math.ceil(total / 20));
  return <section className="panel data-panel">
    <div className="toolbar">
      <div><b className="section-title">Customer relationship management</b><div className="toolbar-hint">{total} registered customer(s), with account profile and order history.</div></div>
      <button className="btn secondary" onClick={() => setRefreshKey((value) => value + 1)}><RefreshCw size={15} /> Refresh</button>
    </div>
    {selected && <div className="operation-detail">
      <div className="panel-head"><div><h3>{selected.customer.firstName} {selected.customer.lastName || ""}</h3><p>{selected.customer.email} · {selected.customer.phone || "No phone on file"}</p></div><button className="icon-btn" onClick={() => setSelected(null)} aria-label="Close customer details"><X size={16} /></button></div>
      <h4>Order history · {selected.orders.length}</h4>
      {selected.orders.length ? <div className="table-wrap"><table><thead><tr><th>ORDER</th><th>DATE</th><th>STATUS</th><th>PAYMENT</th><th>TOTAL</th></tr></thead><tbody>{selected.orders.map((order) => <tr key={order.orderNumber}><td className="strong">{order.orderNumber}</td><td>{dateLabel(order.createdAt)}</td><td>{order.status}</td><td>{order.paymentMethod}</td><td className="strong">{money(order.total)}</td></tr>)}</tbody></table></div> : <p className="muted small">This customer has not placed an order yet.</p>}
    </div>}
    {error && <p className="operation-error" role="alert">{error}</p>}
    <div className="table-wrap"><table><thead><tr><th>CUSTOMER</th><th>EMAIL</th><th>PHONE</th><th>ORDERS</th><th>LAST ORDER</th><th>PROFILE</th></tr></thead>
      <tbody>{customers.map((customer) => <tr key={customer.id}><td className="strong">{customer.firstName} {customer.lastName || ""}</td><td>{customer.email}</td><td>{customer.phone || "—"}</td><td>{customer.orderCount}</td><td>{dateLabel(customer.lastOrderAt)}</td><td><button className="text-btn" onClick={() => void showCustomer(customer.id)}><Eye size={14} /> View</button></td></tr>)}</tbody>
    </table>{loading ? <div className="empty">Loading customers…</div> : !error && !customers.length ? <div className="empty">No customers match this search.</div> : null}</div>
    <div className="table-footer"><span>{total} customer(s)</span><div><button className="btn secondary" disabled={page <= 1} onClick={() => setPage((value) => value - 1)}>Previous</button><span>Page {page} of {pageCount}</span><button className="btn secondary" disabled={page >= pageCount} onClick={() => setPage((value) => value + 1)}>Next</button></div></div>
  </section>;
}

function StaffPanel({ notify }: NotifyProps) {
  const [staff, setStaff] = useState<StaffMember[]>([]);
  const [editing, setEditing] = useState<StaffMember | null>(null);
  const [open, setOpen] = useState(false);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const [form, setForm] = useState({ name: "", email: "", password: "", phone: "" });

  async function load() {
    try {
      setStaff(await resourcesApi.staff.list());
      setError("");
    } catch (reason) {
      setError(errorMessage(reason));
    } finally {
      setLoading(false);
    }
  }
  useEffect(() => { void load(); }, []);

  function add() {
    setEditing(null);
    setForm({ name: "", email: "", password: "", phone: "" });
    setOpen(true);
  }
  function edit(member: StaffMember) {
    setEditing(member);
    setForm({ name: member.name, email: member.email, password: "", phone: member.phone || "" });
    setOpen(true);
  }
  async function save(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setSaving(true);
    try {
      if (editing) await resourcesApi.staff.update(editing.id, { name: form.name, phone: form.phone, active: editing.active });
      else await resourcesApi.staff.create(form);
      await load();
      setOpen(false);
      notify(editing ? "Staff profile updated." : "Staff account created.");
    } catch (reason) {
      setError(errorMessage(reason));
    } finally {
      setSaving(false);
    }
  }
  async function toggle(member: StaffMember) {
    try {
      await resourcesApi.staff.update(member.id, { name: member.name, phone: member.phone || "", active: !member.active });
      await load();
      notify(member.active ? "Staff account disabled." : "Staff account enabled.");
    } catch (reason) {
      notify(errorMessage(reason));
    }
  }

  return <section className="panel data-panel">
    <div className="toolbar"><div><b className="section-title">Staff accounts</b><div className="toolbar-hint">Staff can work with store operations but cannot manage staff accounts or store settings.</div></div><div className="toolbar-actions"><button className="btn secondary" onClick={() => void load()}><RefreshCw size={15} /> Refresh</button><button className="btn primary" onClick={add}><Plus size={15} /> Add staff</button></div></div>
    {error && <p className="operation-error" role="alert">{error}</p>}
    <div className="table-wrap"><table><thead><tr><th>NAME</th><th>EMAIL</th><th>PHONE</th><th>ROLE</th><th>STATUS</th><th>ACTIONS</th></tr></thead><tbody>{staff.map((member) => <tr key={member.id}><td className="strong">{member.name}</td><td>{member.email}</td><td>{member.phone || "—"}</td><td>Staff</td><td><span className={`badge ${member.active ? "success" : "neutral"}`}>{member.active ? "Active" : "Disabled"}</span></td><td><div className="row-actions"><button title="Edit staff" onClick={() => edit(member)}><Pencil size={15} /></button><button title={member.active ? "Disable staff" : "Enable staff"} onClick={() => void toggle(member)}><CheckCircle2 size={15} /></button></div></td></tr>)}</tbody></table>{loading ? <div className="empty">Loading staff…</div> : !staff.length && !error ? <div className="empty">No staff accounts yet.</div> : null}</div>
    {open && <div className="modal-backdrop" onMouseDown={(event) => { if (event.target === event.currentTarget) setOpen(false); }}><div className="modal"><div className="modal-head"><div><span className="eyebrow">ADMINISTRATION</span><h2>{editing ? "Edit staff profile" : "Create staff account"}</h2></div><button className="icon-btn" onClick={() => setOpen(false)} aria-label="Close"><X size={16} /></button></div><form onSubmit={save}>
      <label>Full name<input required minLength={2} maxLength={80} value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} /></label>
      <label>Email address<input required type="email" maxLength={160} disabled={Boolean(editing)} value={form.email} onChange={(event) => setForm({ ...form, email: event.target.value })} /></label>
      {!editing && <label>Temporary password<input required type="password" minLength={12} maxLength={128} value={form.password} onChange={(event) => setForm({ ...form, password: event.target.value })} /><small>Use at least 12 characters. Share it securely with the staff member.</small></label>}
      <label>Phone<input maxLength={30} value={form.phone} onChange={(event) => setForm({ ...form, phone: event.target.value })} /></label>
      <p className="muted small">The account is assigned the limited Staff role. Passwords are stored as hashes.</p>
      <div className="modal-actions"><button type="button" className="btn secondary" onClick={() => setOpen(false)}>Cancel</button><button className="btn primary" disabled={saving}>{saving ? "Saving…" : "Save staff account"}</button></div>
    </form></div></div>}
  </section>;
}

type BannerDraft = { title: string; imageUrl: string; targetUrl: string; active: boolean; sortOrder: number; startsAt: string; endsAt: string };
const emptyBanner: BannerDraft = { title: "", imageUrl: "", targetUrl: "", active: true, sortOrder: 0, startsAt: "", endsAt: "" };
const localDateTimeValue = (value: string | null) => {
  if (!value) return "";
  const date = new Date(value);
  return new Date(date.getTime() - date.getTimezoneOffset() * 60_000).toISOString().slice(0, 16);
};

function BannersPanel({ notify }: NotifyProps) {
  const [banners, setBanners] = useState<Banner[]>([]);
  const [editing, setEditing] = useState<Banner | null>(null);
  const [form, setForm] = useState<BannerDraft>(emptyBanner);
  const [open, setOpen] = useState(false);
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);

  async function load() {
    try { setBanners(await resourcesApi.banners.list()); setError(""); }
    catch (reason) { setError(errorMessage(reason)); }
  }
  useEffect(() => { void load(); }, []);

  function edit(banner: Banner) {
    setEditing(banner);
    setForm({ title: banner.title, imageUrl: banner.imageUrl, targetUrl: banner.targetUrl || "", active: banner.active, sortOrder: banner.sortOrder, startsAt: localDateTimeValue(banner.startsAt), endsAt: localDateTimeValue(banner.endsAt) });
    setOpen(true);
  }
  function add() { setEditing(null); setForm(emptyBanner); setOpen(true); }
  async function save(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (form.startsAt && form.endsAt && new Date(form.endsAt) <= new Date(form.startsAt)) {
      setError("The end date must be later than the start date.");
      return;
    }
    const body = { ...form, startsAt: form.startsAt ? new Date(form.startsAt).toISOString() : null, endsAt: form.endsAt ? new Date(form.endsAt).toISOString() : null };
    setSaving(true);
    try {
      if (editing) await resourcesApi.banners.update(editing.id, body);
      else await resourcesApi.banners.create(body);
      await load();
      setOpen(false);
      notify(editing ? "Banner updated." : "Banner created.");
    } catch (reason) { setError(errorMessage(reason)); }
    finally { setSaving(false); }
  }
  async function remove(banner: Banner) {
    if (!window.confirm(`Delete banner “${banner.title}”?`)) return;
    try { await resourcesApi.banners.remove(banner.id); await load(); notify("Banner deleted."); }
    catch (reason) { notify(errorMessage(reason)); }
  }

  return <section className="panel data-panel">
    <div className="toolbar"><div><b className="section-title">Storefront banners</b><div className="toolbar-hint">Published banners within their scheduled dates appear on the customer homepage.</div></div><div className="toolbar-actions"><button className="btn secondary" onClick={() => void load()}><RefreshCw size={15} /> Refresh</button><button className="btn primary" onClick={add}><Plus size={15} /> Add banner</button></div></div>
    {error && <p className="operation-error" role="alert">{error}</p>}
    <div className="table-wrap"><table><thead><tr><th>BANNER</th><th>DESTINATION</th><th>SCHEDULE</th><th>POSITION</th><th>STATUS</th><th>ACTIONS</th></tr></thead><tbody>{banners.map((banner) => <tr key={banner.id}><td><div className="banner-table-cell"><img src={banner.imageUrl} alt="" /><span className="strong">{banner.title}</span></div></td><td>{banner.targetUrl || "No link"}</td><td>{dateLabel(banner.startsAt)} – {banner.endsAt ? dateLabel(banner.endsAt) : "No end"}</td><td>{banner.sortOrder}</td><td><span className={`badge ${banner.active ? "success" : "neutral"}`}>{banner.active ? "Published" : "Draft"}</span></td><td><div className="row-actions"><button title="Edit banner" onClick={() => edit(banner)}><Pencil size={15} /></button><button title="Delete banner" onClick={() => void remove(banner)}><Trash2 size={15} /></button></div></td></tr>)}</tbody></table>{!banners.length && !error && <div className="empty">No banners created yet.</div>}</div>
    {open && <div className="modal-backdrop" onMouseDown={(event) => { if (event.target === event.currentTarget) setOpen(false); }}><div className="modal"><div className="modal-head"><div><span className="eyebrow">CONTENT</span><h2>{editing ? "Edit banner" : "Create banner"}</h2></div><button className="icon-btn" onClick={() => setOpen(false)} aria-label="Close"><X size={16} /></button></div><form onSubmit={save}>
      <label>Title<input required maxLength={160} value={form.title} onChange={(event) => setForm({ ...form, title: event.target.value })} /></label>
      <label>Image URL<input required maxLength={500} placeholder="/uploads/banner.jpg or https://…" value={form.imageUrl} onChange={(event) => setForm({ ...form, imageUrl: event.target.value })} /></label>
      <label>Destination URL<input maxLength={500} placeholder="/shop or https://…" value={form.targetUrl} onChange={(event) => setForm({ ...form, targetUrl: event.target.value })} /></label>
      <div className="form-row"><label>Start time<input type="datetime-local" value={form.startsAt} onChange={(event) => setForm({ ...form, startsAt: event.target.value })} /></label><label>End time<input type="datetime-local" value={form.endsAt} onChange={(event) => setForm({ ...form, endsAt: event.target.value })} /></label></div>
      <label>Display order<input type="number" min={0} value={form.sortOrder} onChange={(event) => setForm({ ...form, sortOrder: Number(event.target.value) })} /></label>
      <label className="operation-checkbox"><input type="checkbox" checked={form.active} onChange={(event) => setForm({ ...form, active: event.target.checked })} /> Published</label>
      <div className="modal-actions"><button type="button" className="btn secondary" onClick={() => setOpen(false)}>Cancel</button><button className="btn primary" disabled={saving}>{saving ? "Saving…" : "Save banner"}</button></div>
    </form></div></div>}
  </section>;
}

function SettingsPanel({ notify }: NotifyProps) {
  const [settings, setSettings] = useState<StoreSettings | null>(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    resourcesApi.settings.get().then((value) => { if (active) setSettings(value); })
      .catch((reason: unknown) => { if (active) setError(errorMessage(reason)); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, []);

  function update<K extends keyof StoreSettings>(key: K, value: StoreSettings[K]) {
    setSettings((current) => current ? { ...current, [key]: value } : current);
  }
  async function save(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!settings) return;
    setSaving(true);
    try {
      setSettings(await resourcesApi.settings.update(settings));
      setError("");
      notify("Store settings saved.");
    } catch (reason) { setError(errorMessage(reason)); }
    finally { setSaving(false); }
  }

  return <section className="panel data-panel">
    <div className="toolbar"><div><b className="section-title">Store settings</b><div className="toolbar-hint">Changes persist in the database and update checkout pricing and storefront details.</div></div><span className="badge success">Cash on Delivery only</span></div>
    {error && <p className="operation-error" role="alert">{error}</p>}
    {loading ? <div className="empty">Loading store settings…</div> : settings ? <form className="operation-settings" onSubmit={save}>
      <label>Store name<input required maxLength={120} value={settings.storeName} onChange={(event) => update("storeName", event.target.value)} /></label>
      <label>Contact email<input type="email" maxLength={160} value={settings.contactEmail} onChange={(event) => update("contactEmail", event.target.value)} /></label>
      <label>Contact phone<input maxLength={30} value={settings.contactPhone} onChange={(event) => update("contactPhone", event.target.value)} /></label>
      <label>Business address<input maxLength={255} value={settings.contactAddress} onChange={(event) => update("contactAddress", event.target.value)} /></label>
      <label>Logo URL<input maxLength={500} value={settings.logoUrl} onChange={(event) => update("logoUrl", event.target.value)} /></label>
      <div className="form-row"><label>Currency code<input required maxLength={3} pattern="[A-Z]{3}" value={settings.currencyCode} onChange={(event) => update("currencyCode", event.target.value.toUpperCase())} /></label><label>Currency symbol<input required maxLength={8} value={settings.currencySymbol} onChange={(event) => update("currencySymbol", event.target.value)} /></label></div>
      <p className="operation-note">Currency is display-only. Product/order amounts remain stored and calculated in BDT; changing the label does not convert values.</p>
      <div className="form-row"><label>Standard shipping fee<input required type="number" min="0" step="0.01" value={settings.shippingFee} onChange={(event) => update("shippingFee", Number(event.target.value))} /></label><label>Free shipping from<input required type="number" min="0" step="0.01" value={settings.freeShippingThreshold} onChange={(event) => update("freeShippingThreshold", Number(event.target.value))} /></label></div>
      <label>Tax rate (%)<input required type="number" min="0" max="100" step="0.01" value={settings.taxRate} onChange={(event) => update("taxRate", Number(event.target.value))} /><small>Tax is calculated after discounts and added to checkout totals.</small></label>
      <label>Available payment method<input disabled value="Cash on Delivery (COD)" /></label>
      <div className="toolbar-actions"><button className="btn primary" disabled={saving}>{saving ? "Saving…" : "Save configuration"}</button></div>
    </form> : null}
  </section>;
}

function MessagesPanel({ query, notify }: PanelProps) {
  const [messages, setMessages] = useState<ContactMessage[]>([]);
  const [selected, setSelected] = useState<ContactMessage | null>(null);
  const [error, setError] = useState("");

  async function load() {
    try { setMessages(await resourcesApi.messages.list()); setError(""); }
    catch (reason) { setError(errorMessage(reason)); }
  }
  useEffect(() => { void load(); }, []);
  const visible = messages.filter((message) => `${message.name} ${message.email} ${message.subject} ${message.message}`.toLowerCase().includes(query.toLowerCase()));
  async function toggleRead(message: ContactMessage) {
    try {
      const updated = await resourcesApi.messages.markRead(message.id, !message.read);
      setMessages((items) => items.map((item) => item.id === message.id ? updated : item));
      setSelected(updated);
      notify(updated.read ? "Message marked as read." : "Message marked as unread.");
    } catch (reason) { notify(errorMessage(reason)); }
  }
  return <section className="panel data-panel">
    <div className="toolbar"><div><b className="section-title">Contact inbox</b><div className="toolbar-hint">Messages are stored and email delivery status is shown separately.</div></div><button className="btn secondary" onClick={() => void load()}><RefreshCw size={15} /> Refresh</button></div>
    {error && <p className="operation-error" role="alert">{error}</p>}
    {selected && <div className="operation-detail"><div className="panel-head"><div><h3>{selected.subject}</h3><p>{selected.name} · <a href={`mailto:${selected.email}`}>{selected.email}</a> · {selected.phone || "No phone"}</p></div><button className="icon-btn" onClick={() => setSelected(null)} aria-label="Close message"><X size={16} /></button></div><p>{selected.message}</p><small>Email delivery: {selected.status} · Received {dateLabel(selected.createdAt)}</small><button className="btn secondary" onClick={() => void toggleRead(selected)}>{selected.read ? "Mark unread" : "Mark read"}</button></div>}
    <div className="table-wrap"><table><thead><tr><th>SUBJECT</th><th>FROM</th><th>RECEIVED</th><th>DELIVERY</th><th>READ</th><th>VIEW</th></tr></thead><tbody>{visible.map((message) => <tr key={message.id}><td className="strong">{message.subject}</td><td>{message.name} · {message.email}</td><td>{dateLabel(message.createdAt)}</td><td>{message.status}</td><td>{message.read ? "Read" : "Unread"}</td><td><button className="text-btn" onClick={() => { setSelected(message); if (!message.read) void toggleRead(message); }}><Eye size={14} /> Open</button></td></tr>)}</tbody></table>{!visible.length && !error && <div className="empty">No contact messages found.</div>}</div>
  </section>;
}
