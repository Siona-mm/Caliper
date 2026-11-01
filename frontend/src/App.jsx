import { useEffect, useMemo, useState } from "react";
import {
  Bell,
  CalendarBlank,
  CaretDown,
  CaretLeft,
  CaretRight,
  CheckSquare,
  ChartLineUp,
  ChartPieSlice,
  Clock,
  DownloadSimple,
  FileText,
  Gear,
  Graph,
  Info,
  MagnifyingGlass,
  ArrowDown,
  ArrowUp,
  Minus,
  PencilSimple,
  Plus,
  Copy,
  Trash,
  Warning,
  X,
  XCircle,
  UsersThree,
} from "@phosphor-icons/react";
import {
  BrowserRouter,
  NavLink,
  Route,
  Routes,
  useLocation,
  useNavigate,
  useParams,
} from "react-router-dom";
import { deriveFilteredOverview, fetchDashboardOverview, nextCohortFilter, recommendationDeltaTone } from "./services/dashboard";
import { fetchCustomerDetail, fetchCustomerPage } from "./services/customers";
import { archiveScenario, duplicateScenario, fetchScenarioEditor, fetchScenarioEditorOptions, fetchScenarioList, previewScenario, saveScenario } from "./services/scenarios";
import { fetchProfile, login, logout, readStoredUser } from "./services/auth";
import { acknowledgeMonitoringAlert, fetchMonitoringOverview } from "./services/monitoring";
import { fetchModelDetail, fetchModelSummaries } from "./services/models";
import { createReport, downloadReport, fetchReports, rerunReport } from "./services/reports";

const navItems = [
  { label: "Portfolio Overview", to: "/", icon: ChartPieSlice, end: true },
  { label: "Customers", to: "/customers", icon: UsersThree },
  { label: "Macro Scenarios", to: "/macro-scenarios", icon: ChartLineUp },
  { label: "Models", to: "/models", icon: Graph },
  { label: "Monitoring", to: "/monitoring", icon: Bell },
  { label: "Reports", to: "/reports", icon: FileText },
];

const pageNames = {
  "/": "Portfolio Overview",
  "/customers": "Customers",
  "/macro-scenarios": "Macro Scenarios",
  "/models": "Models",
  "/monitoring": "Monitoring",
  "/reports": "Reports",
  "/settings": "Settings",
};

function Logo() {
  return (
    <span style={{ display: "inline-flex", alignItems: "center", gap: 10 }}>
      <svg width="28" height="28" viewBox="0 0 28 28" aria-hidden="true" style={{ flex: "none" }}>
        <path d="M1 13A12 12 0 0 1 13 1V13Z" style={{ fill: "var(--accent)" }} />
        <path d="M27 15A12 12 0 0 1 15 27V15Z" style={{ fill: "var(--accent)" }} />
      </svg>
      <span className="logo-name" style={{ color: "var(--text)", fontSize: 19, fontWeight: 600, letterSpacing: "-0.02em", lineHeight: 1 }}>
        Caliper
      </span>
    </span>
  );
}

function Sidebar() {
  return (
    <aside className="sidebar" aria-label="Primary navigation">
      <div className="brand">
        <Logo />
      </div>
      <nav className="primary-nav">
        {navItems.map(({ label, to, icon: Icon, end }) => (
          <NavLink key={to} to={to} end={end} aria-label={label} title={label} className={({ isActive }) => `nav-item${isActive ? " nav-item--active" : ""}`}>
            <Icon size={23} weight="regular" aria-hidden="true" />
            <span>{label}</span>
          </NavLink>
        ))}
      </nav>
      <div className="sidebar-footer">
        <NavLink to="/settings" aria-label="Settings" title="Settings" className={({ isActive }) => `nav-item nav-item--settings${isActive ? " nav-item--active" : ""}`}>
          <Gear size={23} weight="regular" aria-hidden="true" />
          <span>Settings</span>
        </NavLink>
      </div>
    </aside>
  );
}

function TopBar({ user, onLogout }) {
  const [portfolioOpen, setPortfolioOpen] = useState(false);
  const [notificationsOpen, setNotificationsOpen] = useState(false);
  const [profileOpen, setProfileOpen] = useState(false);
  const [monitoring, setMonitoring] = useState(null);
  const [monitoringError, setMonitoringError] = useState("");

  useEffect(() => {
    let active = true;
    const loadAlerts = () => fetchMonitoringOverview().then((payload) => {
      if (active) { setMonitoring(payload); setMonitoringError(""); }
    }).catch((error) => { if (active) setMonitoringError(error.message); });
    loadAlerts();
    window.addEventListener("caliper:alerts-changed", loadAlerts);
    return () => { active = false; window.removeEventListener("caliper:alerts-changed", loadAlerts); };
  }, []);

  const openAlertCount = monitoring ? monitoring.summary.critical + monitoring.summary.warning + monitoring.summary.info : 0;

  return (
    <header className="topbar">
      <div className="menu-wrap">
        <button type="button" className="portfolio-select" aria-expanded={portfolioOpen} onClick={() => setPortfolioOpen((open) => !open)}>
          <span>Portfolio: <strong>Total Portfolio</strong></span>
          <CaretDown size={15} aria-hidden="true" />
        </button>
        {portfolioOpen && (
          <div className="popover portfolio-menu">
            <button type="button">Total Portfolio</button>
            <button type="button" disabled>Saved portfolios coming later</button>
          </div>
        )}
      </div>
      <div className="topbar-actions">
        <div className="date-display">
          <CalendarBlank size={20} aria-hidden="true" />
          <span>{new Intl.DateTimeFormat("en-US", { year: "numeric", month: "long", day: "numeric" }).format(new Date())}</span>
        </div>
        <label className="search-field">
          <MagnifyingGlass size={19} aria-hidden="true" />
          <span className="sr-only">Search</span>
          <input type="search" placeholder="Search..." />
        </label>
        <div className="menu-wrap">
          <button type="button" className="icon-button notification-trigger" aria-label={`Notifications${openAlertCount ? `, ${openAlertCount} open` : ""}`} aria-expanded={notificationsOpen} onClick={() => setNotificationsOpen((open) => !open)}>
            <Bell size={22} aria-hidden="true" />
            {openAlertCount > 0 && <span className="notification-count" aria-hidden="true">{openAlertCount > 9 ? "9+" : openAlertCount}</span>}
          </button>
          {notificationsOpen && (
            <div className="popover notification-menu">
              <strong>Notifications</strong>
              {!monitoring && !monitoringError && <span>Loading alerts…</span>}
              {monitoringError && <span>Alerts are temporarily unavailable.</span>}
              {monitoring?.alerts.filter((alert) => alert.status === "open").slice(0, 3).map((alert) => <div className="notification-preview" key={alert.alertId}><i className={`severity-dot severity-dot--${alert.severity}`} aria-hidden="true" /><span>{alert.title}</span></div>)}
              {monitoring && openAlertCount === 0 && <span>You’re all caught up.</span>}
              <NavLink className="notification-view-all" to="/monitoring" onClick={() => setNotificationsOpen(false)}>View all alerts</NavLink>
            </div>
          )}
        </div>
        <div className="menu-wrap">
          <button type="button" className="profile-trigger" aria-label="Open analyst menu" aria-expanded={profileOpen} onClick={() => setProfileOpen((open) => !open)}>
            <span className="avatar avatar--small" aria-hidden="true">{user.email.slice(0, 2).toUpperCase()}</span>
            <CaretDown size={15} aria-hidden="true" />
          </button>
          {profileOpen && (
            <div className="popover profile-menu">
              <strong>{user.role}</strong>
              <span>{user.email}</span>
              <NavLink to="/settings">Account settings</NavLink>
              <button type="button" onClick={onLogout}>Sign out</button>
            </div>
          )}
        </div>
      </div>
    </header>
  );
}

const numberFormatter = new Intl.NumberFormat("en-US");
const currencyFormatter = new Intl.NumberFormat("en-US", { style: "currency", currency: "USD", maximumFractionDigits: 0 });

function percentFromProbability(value) {
  const numericValue = Number(value) || 0;
  return numericValue <= 1 ? numericValue * 100 : numericValue;
}

function portfolioPercent(count, total) {
  return total ? (count / total) * 100 : 0;
}

function SplitValue({ value }) {
  const text = String(value);
  const dot = text.indexOf(".");
  if (dot === -1) return text;
  return <>{text.slice(0, dot)}<span className="kpi-decimal">{text.slice(dot)}</span></>;
}

function KpiCard({ icon: Icon, tone, label, value, subtext, plain = false }) {
  return (
    <article className={`kpi-card${plain ? ` kpi-card--${tone}` : ""}`}>
      {!plain && <div className={`kpi-icon kpi-icon--${tone}`}><Icon size={25} weight="regular" aria-hidden="true" /></div>}
      <div className="kpi-copy">
        <span className="kpi-label">{label}</span>
        <strong className="kpi-value"><SplitValue value={value} /></strong>
        <span className={`kpi-subtext kpi-subtext--${tone}`}>{subtext}</span>
      </div>
    </article>
  );
}

function RecommendationDistributionVisual({ activeFilter, distribution, onFilterChange, interactive = true }) {
  const distributionByName = useMemo(() => Object.fromEntries(distribution.map((item) => [item.recommendation, item.customerCount])), [distribution]);
  const deltaByName = useMemo(() => Object.fromEntries(distribution.map((item) => [item.recommendation, item.percentagePointDelta])), [distribution]);
  const segmentValues = [
    { key: "approve", label: "Approve", count: distributionByName.Approve || 0, delta: deltaByName.Approve },
    { key: "review", label: "Review", count: distributionByName.Review || 0, delta: deltaByName.Review },
    { key: "reject", label: "Reject", count: distributionByName.Reject || 0, delta: deltaByName.Reject },
  ];
  const distributionTotal = segmentValues.reduce((sum, segment) => sum + segment.count, 0);
  const segments = segmentValues.map((segment) => ({ ...segment, percent: portfolioPercent(segment.count, distributionTotal) }));

  function deltaPresentation(segment) {
    if (segment.delta === null || segment.delta === undefined) return null;

    const roundedDelta = Number(segment.delta.toFixed(1));
    const tone = recommendationDeltaTone(segment.label, roundedDelta);
    const Icon = roundedDelta > 0 ? ArrowUp : roundedDelta < 0 ? ArrowDown : Minus;
    const direction = roundedDelta > 0 ? "up" : roundedDelta < 0 ? "down" : "unchanged";
    const value = roundedDelta > 0 ? `+${roundedDelta.toFixed(1)}pp` : `${roundedDelta.toFixed(1)}pp`;

    return { Icon, tone, direction, value };
  }

  return (
    <>
      <div className="distribution-labels">
        {segments.map((segment) => {
          const delta = deltaPresentation(segment);
          const DeltaIcon = delta?.Icon;
          return (
            <button type="button" disabled={!interactive} className={`distribution-label distribution-label--${segment.key}${activeFilter && activeFilter !== segment.key ? " distribution-choice--dimmed" : ""}${activeFilter === segment.key ? " distribution-choice--selected" : ""}`} style={{ width: `${segment.percent}%` }} key={segment.key} aria-pressed={interactive ? activeFilter === segment.key : undefined} onClick={() => interactive && onFilterChange(segment.key)}>
              <strong>{segment.label}</strong>
              <div className="distribution-value-row">
                <span>{numberFormatter.format(segment.count)} ({segment.percent.toFixed(1)}%)</span>
                {delta && (
                  <span className={`distribution-delta distribution-delta--${delta.tone}`} aria-label={`${segment.label} share ${delta.direction} ${Math.abs(segment.delta).toFixed(1)} percentage points from the prior snapshot`}>
                    <DeltaIcon size={10} weight="bold" aria-hidden="true" />
                    {delta.value}
                  </span>
                )}
              </div>
            </button>
          );
        })}
      </div>

      <div className="distribution-bar" aria-label="Recommendation distribution stacked bar">
        {segments.map((segment) => (
          <button type="button" disabled={!interactive} className={`distribution-segment distribution-segment--${segment.key}${activeFilter && activeFilter !== segment.key ? " distribution-choice--dimmed" : ""}${activeFilter === segment.key ? " distribution-choice--selected" : ""}`} style={{ width: `${segment.percent}%` }} key={segment.key} title={`${segment.label}: ${segment.percent.toFixed(1)}%`} aria-label={interactive ? `Filter dashboard by ${segment.label} customers` : `${segment.label}: ${segment.percent.toFixed(1)}%`} aria-pressed={interactive ? activeFilter === segment.key : undefined} onClick={() => interactive && onFilterChange(segment.key)} />
        ))}
      </div>
      <div className="distribution-axis" aria-hidden="true">
        {[0, 20, 40, 60, 80, 100].map((tick) => <span key={tick}>{tick}%</span>)}
      </div>
      <p className="distribution-caption">% of Portfolio ({numberFormatter.format(distributionTotal)} Customers)</p>
    </>
  );
}

function DistributionCard({ activeFilter, distribution, onFilterChange }) {
  function exportDistribution() {
    const total = distribution.reduce((sum, item) => sum + item.customerCount, 0);
    const rows = ["recommendation,customer_count,portfolio_percent,percentage_point_delta", ...distribution.map((item) => `${item.recommendation},${item.customerCount},${portfolioPercent(item.customerCount, total).toFixed(1)},${item.percentagePointDelta ?? ""}`)];
    const url = URL.createObjectURL(new Blob([rows.join("\n")], { type: "text/csv" }));
    const link = document.createElement("a"); link.href = url; link.download = "caliper-recommendation-distribution.csv"; link.click(); URL.revokeObjectURL(url);
  }
  return <section className="dashboard-card distribution-card" aria-labelledby="distribution-title"><div className="card-heading-row"><div className="card-title-with-info"><h2 id="distribution-title">Current Recommendation Distribution</h2><Info size={16} aria-label="Current recommendation mix across the portfolio" /></div><div className="distribution-tools"><button type="button" className="download-button" onClick={exportDistribution} aria-label="Download recommendation distribution"><DownloadSimple size={21} aria-hidden="true" /></button></div></div><RecommendationDistributionVisual activeFilter={activeFilter} distribution={distribution} onFilterChange={onFilterChange} /></section>;
}

const scenarioPresentation = {
  current_macro: { label: "Current Macro", subtitle: "Mid Expansion", tone: "current" },
  baseline: { label: "Baseline", subtitle: "Central Case Outlook", tone: "baseline" },
  recovery: { label: "Recovery", subtitle: "Stronger Growth Path", tone: "recovery" },
  mild_stress: { label: "Mild Stress", subtitle: "Growth Slowdown", tone: "mild" },
  severe_stress: { label: "Severe Stress", subtitle: "Recessionary Downturn", tone: "severe" },
};

const dateFormatter = new Intl.DateTimeFormat("en-US", {
  year: "numeric",
  month: "long",
  day: "numeric",
  timeZone: "UTC",
});

function formatSnapshotDate(value) {
  const date = new Date(`${value}T00:00:00Z`);
  return Number.isNaN(date.getTime()) ? value : dateFormatter.format(date);
}

function MacroPanel({ snapshot }) {
  const metrics = [
    ["Macro Score", snapshot.macroScore.toFixed(2)],
    ["Snapshot Date", formatSnapshotDate(snapshot.snapshotDate)],
    ["Macro Multiplier", `${snapshot.macroMultiplier.toFixed(2)}x`],
    ["Unemployment Rate (U3)", `${snapshot.unemploymentRate.toFixed(1)}%`],
    ["GDP Growth (YoY)", `${snapshot.gdpGrowthYoy.toFixed(2)}%`],
    ["Inflation (YoY)", `${snapshot.inflationYoy.toFixed(2)}%`],
    ["Fed Funds Rate", `${snapshot.fedFundsRate.toFixed(2)}%`],
    ["Yield Curve (10Y–2Y)", `${snapshot.yieldCurve10y2y.toFixed(2)}%`],
  ];

  return (
    <section className="dashboard-card macro-panel" aria-labelledby="macro-title">
      <div className="macro-heading">
        <div className="card-title-with-info">
          <h2 id="macro-title">Current Macro</h2>
          <span className={`regime-pill regime-pill--${snapshot.macroRegime.toLowerCase()}`}>{snapshot.macroRegime}</span>
          <Info size={16} aria-label="Latest portfolio macroeconomic snapshot" />
        </div>
      </div>
      <dl className="macro-metrics">
        {metrics.map(([label, value]) => (
          <div className="macro-metric" key={label}>
            <dt>{label}</dt>
            <dd>{value}</dd>
          </div>
        ))}
      </dl>
    </section>
  );
}

function ScenarioCard({ scenario }) {
  const presentation = scenarioPresentation[scenario.scenario];
  const total = scenario.approveCount + scenario.reviewCount + scenario.rejectCount;
  const decisions = [
    ["Approve", scenario.approveCount, "approve"],
    ["Review", scenario.reviewCount, "review"],
    ["Reject", scenario.rejectCount, "reject"],
  ];

  return (
    <article className={`scenario-card scenario-card--${presentation.tone}`}>
      <div className="scenario-copy">
        <strong>{scenario.scenarioName || presentation.label}</strong>
        <span>{presentation.subtitle}</span>
      </div>
      <div className="scenario-probability">{percentFromProbability(scenario.avgDefaultProbability).toFixed(2)}%</div>
      <span className="scenario-breakdown-label">Decision Composition</span>
      <div className="scenario-composition" aria-label={`${presentation.label} decision composition`}>
        {decisions.map(([label, count, tone]) => (
          <span className={`scenario-composition__${tone}`} style={{ width: `${portfolioPercent(count, total)}%` }} key={label} />
        ))}
      </div>
      <dl className="scenario-decisions">
        {decisions.map(([label, count, tone]) => (
          <div key={label}>
            <dt><span className={`status-dot status-dot--${tone}`} />{label}</dt>
            <dd>{numberFormatter.format(count)}</dd>
          </div>
        ))}
      </dl>
    </article>
  );
}

function ScenarioComparison({ scenarios }) {
  const orderedScenarios = Object.keys(scenarioPresentation).map((key) => scenarios.find((scenario) => scenario.scenario === key));
  return (
    <section className="dashboard-card scenario-section" aria-labelledby="scenario-title">
      <div className="card-title-with-info">
        <h2 id="scenario-title">Scenario Impact Comparison</h2>
        <Info size={16} aria-label="Portfolio performance under five macro scenarios" />
      </div>
      <div className="scenario-grid">
        {orderedScenarios.map((scenario) => <ScenarioCard scenario={scenario} key={scenario.scenario} />)}
      </div>
    </section>
  );
}

function CustomerTable({ customers, compact = false, onSort, sortDirection = "desc", emptyMessage = "No customer records are available." }) {
  const navigate = useNavigate();
  const openCustomer = (customerId) => navigate(`/customers/${customerId}`);

  if (customers.length === 0) {
    return <div className="table-empty-state" role="status"><UsersThree size={26} aria-hidden="true" /><strong>No customers found</strong><span>{emptyMessage}</span></div>;
  }

  return (
    <div className="customer-table-wrap">
      <table className={`customer-table${compact ? " customer-table--compact" : ""}`}>
        <thead>
          <tr>
            <th>Customer ID</th><th>Age</th><th>Credit Limit</th>
            <th><button type="button" className="sort-button" onClick={onSort} disabled={!onSort} aria-label={onSort ? `Sort Adjusted PD ${sortDirection === "desc" ? "ascending" : "descending"}` : undefined}>Adjusted PD{onSort && (sortDirection === "desc" ? <CaretDown size={12} aria-hidden="true" /> : <ArrowUp size={12} aria-hidden="true" />)}</button></th>
            {!compact && <th>Risk Band</th>}<th>Recommendation</th>{!compact && <th>Reason</th>}
          </tr>
        </thead>
        <tbody>
          {customers.map((customer) => (
            <tr key={customer.customerId} role="link" tabIndex={0} onClick={() => openCustomer(customer.customerId)} onKeyDown={(event) => { if (event.key === "Enter" || event.key === " ") openCustomer(customer.customerId); }}>
              <td>{customer.customerId}</td><td>{customer.age}</td><td>{currencyFormatter.format(customer.limitBal)}</td><td>{percentFromProbability(customer.macroAdjustedDefaultProbability).toFixed(2)}%</td>
              {!compact && <td><span className="risk-band"><span className={`status-dot status-dot--${customer.macroAdjustedRiskBand.toLowerCase()}`} />{customer.macroAdjustedRiskBand}</span></td>}
              <td><span className={`recommendation-badge recommendation-badge--${customer.macroAdjustedRecommendation.toLowerCase()}`}>{customer.macroAdjustedRecommendation}</span></td>
              {!compact && <td className="customer-reason">{customer.reason || "—"}</td>}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function HighRiskWatchlist({ customers }) {
  return (
    <section className="dashboard-card watchlist-card" aria-labelledby="watchlist-title">
      <div className="card-heading-row"><div className="card-title-with-info"><h2 id="watchlist-title">High-Risk Customer Watchlist</h2><Info size={16} aria-label="Customers with the highest macro-adjusted default probability" /></div><NavLink className="text-link" to="/customers">View all</NavLink></div>
      <CustomerTable customers={customers.slice(0, 5)} compact emptyMessage="No customers currently meet the high-risk watchlist criteria." />
    </section>
  );
}

function paginationItems(page, totalPages) {
  const last = Math.max(1, totalPages);
  if (last <= 7) return Array.from({ length: last }, (_, index) => index);
  const start = Math.max(0, Math.min(page - 2, last - 5));
  const items = Array.from({ length: 5 }, (_, index) => start + index);
  if (items[0] > 0) items.unshift("start-gap");
  if (items.at(-1) < last - 1) items.push("end-gap");
  return items;
}

function DataStateCard({ title, message, onRetry, kind = "error" }) {
  const StateIcon = kind === "loading" ? Clock : Warning;
  return (
    <section className="page data-state-page" aria-live="polite">
      <div className={`placeholder-card data-state-card data-state-card--${kind}`}>
        <StateIcon size={28} aria-hidden="true" />
        <h1>{title}</h1>
        <p>{message}</p>
        {onRetry && <button type="button" className="primary-button" onClick={onRetry}>Retry backend request</button>}
      </div>
    </section>
  );
}

function CustomersPage() {
  const [customerPage, setCustomerPage] = useState(null);
  const [page, setPage] = useState(0);
  const [sortDirection, setSortDirection] = useState("desc");
  const [dataState, setDataState] = useState("loading");
  const [requestError, setRequestError] = useState("");
  const [reloadKey, setReloadKey] = useState(0);

  useEffect(() => {
    const controller = new AbortController();
    setDataState("loading");
    setRequestError("");
    fetchCustomerPage({ page, size: 10, sortDirection, signal: controller.signal }).then((payload) => { setCustomerPage(payload); setDataState("live"); }).catch((error) => {
      if (error.name !== "AbortError") {
        setCustomerPage(null);
        setRequestError(error.message);
        setDataState("error");
      }
    });
    return () => controller.abort();
  }, [page, sortDirection, reloadKey]);

  if (dataState === "loading" && !customerPage) return <DataStateCard kind="loading" title="Loading customers" message="Requesting the current customer page from the Caliper backend." />;
  if (dataState === "error" || !customerPage) return <DataStateCard title="Customer data unavailable" message={requestError || "The backend did not return customer data."} onRetry={() => setReloadKey((value) => value + 1)} />;

  const firstRow = customerPage.totalCustomers === 0 ? 0 : page * customerPage.size + 1;
  const lastRow = Math.min((page + 1) * customerPage.size, customerPage.totalCustomers);

  return (
    <section className="page customers-page" aria-labelledby="customers-title">
      <div className="page-heading-row"><div><h1 id="customers-title">Customers</h1><p>Portfolio risk records ordered by macro-adjusted default probability.</p></div><span>{numberFormatter.format(customerPage.totalCustomers)} customers</span></div>
      <span className="sr-only" role="status" aria-live="polite">{dataState === "loading" ? "Refreshing customers from the backend." : "Customers loaded from the backend."}</span>
      <section className="dashboard-card customers-card" aria-label="Customer risk list">
        <CustomerTable customers={customerPage.customers} sortDirection={sortDirection} onSort={() => { setPage(0); setSortDirection((direction) => direction === "desc" ? "asc" : "desc"); }} />
        <div className="pagination-row"><span>Showing {numberFormatter.format(firstRow)}–{numberFormatter.format(lastRow)} of {numberFormatter.format(customerPage.totalCustomers)}</span><nav className="pagination" aria-label="Customer pages">
          <button type="button" onClick={() => setPage((current) => Math.max(0, current - 1))} disabled={page === 0} aria-label="Previous page"><CaretLeft size={15} /></button>
          {paginationItems(page, customerPage.totalPages).map((item) => item === "start-gap" || item === "end-gap" ? <span className="pagination-gap" key={item}>…</span> : <button type="button" className={item === page ? "pagination-page--active" : ""} onClick={() => setPage(item)} aria-current={item === page ? "page" : undefined} key={item}>{item + 1}</button>)}
          <button type="button" onClick={() => setPage((current) => Math.min(customerPage.totalPages - 1, current + 1))} disabled={page >= customerPage.totalPages - 1} aria-label="Next page"><CaretRight size={15} /></button>
        </nav></div>
      </section>
    </section>
  );
}

const detailScenarioPresentation = {
  baseline: { label: "Baseline (Current Macro)", tone: "current" },
  recovery: { label: "Recovery", tone: "recovery" },
  mild_stress: { label: "Mild Stress", tone: "mild" },
  severe_stress: { label: "Severe Stress", tone: "severe" },
};

function normalizedTone(value) {
  const normalized = String(value).toLowerCase();
  if (normalized === "approve" || normalized === "low") return "approve";
  if (normalized === "reject" || normalized === "critical") return "reject";
  return "review";
}

function RiskValue({ value }) {
  const tone = normalizedTone(value);
  return <span className="risk-band"><span className={`status-dot status-dot--${tone}`} />{value}</span>;
}

function RecommendationValue({ value }) {
  return <span className={`recommendation-badge recommendation-badge--${normalizedTone(value)}`}>{value}</span>;
}

function DetailStat({ label, children, accent }) {
  return <div className="detail-stat"><span>{label}</span><div className={accent ? `detail-stat__value detail-stat__value--${accent}` : "detail-stat__value"}>{children}</div></div>;
}

function CustomerDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const customerId = Number(id);
  const [payload, setPayload] = useState(null);
  const [dataState, setDataState] = useState("loading");
  const [requestError, setRequestError] = useState("");
  const [reloadKey, setReloadKey] = useState(0);

  useEffect(() => {
    if (!Number.isInteger(customerId) || customerId <= 0) {
      setPayload(null);
      setRequestError("Customer ID must be a positive integer.");
      setDataState("error");
      return undefined;
    }
    const controller = new AbortController();
    setDataState("loading");
    setRequestError("");
    fetchCustomerDetail(customerId, { signal: controller.signal }).then((response) => {
      setPayload(response);
      setDataState("live");
    }).catch((error) => {
      if (error.name !== "AbortError") {
        setPayload(null);
        setRequestError(error.message);
        setDataState("error");
      }
    });
    return () => controller.abort();
  }, [customerId, reloadKey]);

  if (dataState === "loading" && !payload) return <DataStateCard kind="loading" title={`Loading customer ${id}`} message="Requesting the current customer detail from the Caliper backend." />;
  if (dataState === "error" || !payload) return <DataStateCard title="Customer detail unavailable" message={requestError || "The backend did not return customer detail."} onRetry={Number.isInteger(customerId) && customerId > 0 ? () => setReloadKey((value) => value + 1) : undefined} />;

  const { detail, navigation } = payload;
  const macroChange = detail.macroPdChange * 100;
  const macroChangeTone = macroChange < 0 ? "approve" : macroChange > 0 ? "reject" : undefined;
  const information = [
    ["Customer ID", detail.customerId],
    ["Sex Code", detail.sex],
    ["Actual Default Next Month", detail.actualDefaultNextMonth],
    ["Age", detail.age],
    ["Education Code", detail.education],
    ["Predicted Default", detail.predictedDefault],
    ["Credit Limit", currencyFormatter.format(detail.limitBalance)],
    ["Marriage Code", detail.marriage],
  ];
  const macroRows = [
    ["Macro Regime", detail.macroRegime, detail.macroRegime, "—"],
    ["Macro Score", detail.macroScore.toFixed(2), detail.macroScore.toFixed(2), "0.00"],
    ["Macro Multiplier", `${detail.macroMultiplier.toFixed(2)}x`, `${detail.macroMultiplier.toFixed(2)}x`, "0.00x"],
    ["Default Probability", `${percentFromProbability(detail.baseDefaultProbability).toFixed(2)}%`, `${percentFromProbability(detail.macroAdjustedDefaultProbability).toFixed(2)}%`, `${macroChange > 0 ? "+" : ""}${macroChange.toFixed(2)} pp`],
  ];
  const orderedScenarios = Object.keys(detailScenarioPresentation).map((key) => detail.scenarios.find((scenario) => scenario.scenario === key));

  return (
    <section className="page customer-detail-page" aria-labelledby="customer-detail-title">
      <div className="detail-toolbar">
        <nav className="detail-breadcrumb" aria-label="Breadcrumb"><button type="button" onClick={() => navigate("/customers")}><CaretLeft size={17} />Customers</button><span>/</span><span>Customer {detail.customerId}</span></nav>
        <div className="detail-navigation">
          <button type="button" disabled={navigation.previousCustomerId === null} onClick={() => navigate(`/customers/${navigation.previousCustomerId}`)}><CaretLeft size={16} />Previous Customer</button>
          <button type="button" disabled={navigation.nextCustomerId === null} onClick={() => navigate(`/customers/${navigation.nextCustomerId}`)}>Next Customer<CaretRight size={16} /></button>
        </div>
      </div>
      <div className="detail-heading-row">
        <div className="detail-heading"><h1 id="customer-detail-title">Customer {detail.customerId}</h1><span className="detail-alert detail-alert--critical"><Warning size={19} />{detail.macroAdjustedRiskBand} Risk</span><span className="detail-alert detail-alert--reject"><XCircle size={19} />{detail.macroAdjustedRecommendation} Recommendation</span></div>
        <button type="button" className="detail-back-button" onClick={() => navigate("/customers")}><CaretLeft size={16} />Back to Customers</button>
      </div>

      <section className="dashboard-card detail-stat-row" aria-label="Customer risk summary">
        <DetailStat label="Base Default Probability">{percentFromProbability(detail.baseDefaultProbability).toFixed(2)}%<RiskValue value={detail.baseRiskBand} /></DetailStat>
        <DetailStat label="Macro-Adjusted PD">{percentFromProbability(detail.macroAdjustedDefaultProbability).toFixed(2)}%<RiskValue value={detail.macroAdjustedRiskBand} /></DetailStat>
        <DetailStat label="PD Change (Macro)" accent={macroChangeTone}>{macroChange > 0 ? "+" : ""}{macroChange.toFixed(2)} pp<span className="detail-change-caption">{macroChange < 0 ? <ArrowDown size={15} /> : macroChange > 0 ? <ArrowUp size={15} /> : <Minus size={15} />}{macroChange < 0 ? "Decrease" : macroChange > 0 ? "Increase" : "No change"}</span></DetailStat>
        <DetailStat label="Adjusted Recommendation"><RecommendationValue value={detail.macroAdjustedRecommendation} /></DetailStat>
        <DetailStat label="Actual Default Next Month">{detail.actualDefaultNextMonth}</DetailStat>
        <DetailStat label="Predicted Default">{detail.predictedDefault}</DetailStat>
      </section>

      <div className="customer-detail-grid">
        <section className="dashboard-card detail-card" aria-labelledby="customer-information-title"><h2 id="customer-information-title">Customer Information</h2><dl className="customer-information-grid">{information.map(([label, value]) => <div key={label}><dt>{label}</dt><dd>{value}</dd></div>)}</dl></section>
        <section className="dashboard-card detail-card" aria-labelledby="macro-adjustment-title">
          <h2 id="macro-adjustment-title">Macro Adjustment <span>(Snapshot as of {formatSnapshotDate(detail.macroSnapshotDate)})</span></h2>
          <div className="macro-adjustment-table" role="table" aria-label="Macro adjustment comparison">
            <div className="macro-adjustment-row macro-adjustment-row--head" role="row"><span /><span>Base (Current Macro)</span><span>Current (Macro-Adjusted)</span><span>Change</span></div>
            {macroRows.map(([label, base, current, change]) => <div className="macro-adjustment-row" role="row" key={label}><span>{label}</span><strong>{base}</strong><strong>{current}</strong><strong className={label === "Default Probability" ? `macro-change macro-change--${macroChangeTone}` : ""}>{change}</strong></div>)}
            <div className="macro-adjustment-row" role="row"><span>Risk Band</span><strong><RiskValue value={detail.baseRiskBand} /></strong><strong><RiskValue value={detail.macroAdjustedRiskBand} /></strong><strong>—</strong></div>
            <div className="macro-adjustment-row" role="row"><span>Recommendation</span><strong><RecommendationValue value={detail.baseRecommendation} /></strong><strong><RecommendationValue value={detail.macroAdjustedRecommendation} /></strong><strong>—</strong></div>
          </div>
        </section>
      </div>

      <section className="dashboard-card detail-scenarios" aria-labelledby="detail-scenarios-title"><div className="card-title-with-info"><h2 id="detail-scenarios-title">Scenario Analysis</h2><Info size={16} aria-label="Customer probability of default under four scenarios" /></div><div className="detail-scenario-grid">{orderedScenarios.map((scenario) => {
        const presentation = detailScenarioPresentation[scenario.scenario];
        const change = scenario.pdChange * 100;
        const changeTone = change < 0 ? "approve" : change > 0 ? "reject" : "neutral";
        return <article className={`detail-scenario-card scenario-card--${presentation.tone}`} key={scenario.scenario}><strong>{presentation.label}</strong><div className="detail-scenario-probability">{percentFromProbability(scenario.defaultProbability).toFixed(2)}%</div><RiskValue value={scenario.riskBand} /><div className="detail-scenario-change"><span>Change vs. Current</span><strong className={`detail-scenario-change--${changeTone}`}>{change > 0 ? "+" : ""}{change.toFixed(2)} pp</strong></div></article>;
      })}</div></section>
      <p className="detail-footnote">PD = Probability of Default</p>
    </section>
  );
}

function PortfolioOverview() {
  const [dashboard, setDashboard] = useState(null);
  const [dataState, setDataState] = useState("loading");
  const [requestError, setRequestError] = useState("");
  const [reloadKey, setReloadKey] = useState(0);
  const [activeCohortFilter, setActiveCohortFilter] = useState(null);

  useEffect(() => {
    const controller = new AbortController();
    setDataState("loading");
    setRequestError("");
    fetchDashboardOverview({ recommendation: activeCohortFilter, signal: controller.signal })
      .then((payload) => {
        setDashboard(payload);
        setDataState("live");
      })
      .catch((error) => {
        if (error.name !== "AbortError") {
          setDashboard(null);
          setRequestError(error.message);
          setDataState("error");
        }
      });
    return () => controller.abort();
  }, [activeCohortFilter, reloadKey]);

  if (dataState === "loading" && !dashboard) return <DataStateCard kind="loading" title="Loading portfolio" message="Requesting current dashboard data from the Caliper backend." />;
  if (dataState === "error" || !dashboard) return <DataStateCard title="Portfolio data unavailable" message={requestError || "The backend did not return portfolio data."} onRetry={() => setReloadKey((value) => value + 1)} />;

  const { recommendationDistribution, macroSnapshot, macroScenarios, topRiskCustomers } = dashboard;
  const overview = deriveFilteredOverview(dashboard);
  const total = overview.totalCustomers;
  const cohortLabel = activeCohortFilter ? `${activeCohortFilter[0].toUpperCase()}${activeCohortFilter.slice(1)}` : null;
  const percentageScope = activeCohortFilter ? "of filtered cohort" : "of portfolio";
  const metrics = [
    { label: "Total Customers", value: numberFormatter.format(total), subtext: activeCohortFilter ? `${portfolioPercent(total, dashboard.filterContext.totalCustomers).toFixed(1)}% of portfolio` : "100% of portfolio", icon: UsersThree, tone: "neutral" },
    { label: "Average Macro-Adjusted PD", value: `${percentFromProbability(overview.avgMacroAdjustedDefaultProbability).toFixed(2)}%`, subtext: activeCohortFilter ? "filtered cohort average" : "of portfolio", icon: ChartLineUp, tone: "info" },
    { label: "Critical", value: numberFormatter.format(overview.criticalCustomers), subtext: `${portfolioPercent(overview.criticalCustomers, total).toFixed(1)}% ${percentageScope}`, icon: Warning, tone: "critical" },
    { label: "Review", value: numberFormatter.format(overview.reviewCount), subtext: `${portfolioPercent(overview.reviewCount, total).toFixed(1)}% ${percentageScope}`, icon: Clock, tone: "review" },
    { label: "Approve", value: numberFormatter.format(overview.approveCount), subtext: `${portfolioPercent(overview.approveCount, total).toFixed(1)}% ${percentageScope}`, icon: CheckSquare, tone: "approve" },
    { label: "Reject", value: numberFormatter.format(overview.rejectCount), subtext: `${portfolioPercent(overview.rejectCount, total).toFixed(1)}% ${percentageScope}`, icon: XCircle, tone: "reject" },
  ];

  return (
    <section className="page page--overview" aria-labelledby="page-title">
      <header className="overview-page-heading">
        <span className="overview-eyebrow">Portfolio intelligence</span>
        <h1 id="page-title">Portfolio Overview</h1>
        <p>Macro-adjusted credit risk, recommendation mix, and scenario movement.</p>
      </header>
      {activeCohortFilter && (
        <div className="overview-filter-row">
          <span className="cohort-filter-chip">Filtered: {cohortLabel}<button type="button" onClick={() => setActiveCohortFilter(null)} aria-label={`Clear ${cohortLabel} filter`}><X size={13} weight="bold" aria-hidden="true" /></button></span>
        </div>
      )}
      <span className="sr-only" role="status" aria-live="polite">
        {dataState === "live" ? "Portfolio metrics loaded from the backend." : "Refreshing portfolio metrics from the backend."}
      </span>
      <div className="kpi-row" aria-label="Portfolio key metrics">
        {metrics.map((metric) => <KpiCard {...metric} plain key={metric.label} />)}
      </div>
      <div className="overview-grid">
        <DistributionCard activeFilter={activeCohortFilter} distribution={recommendationDistribution} onFilterChange={(selectedFilter) => setActiveCohortFilter((currentFilter) => nextCohortFilter(currentFilter, selectedFilter))} />
        <MacroPanel snapshot={macroSnapshot} />
      </div>
      <div className="lower-grid"><ScenarioComparison scenarios={macroScenarios} /><HighRiskWatchlist customers={topRiskCustomers} /></div>
    </section>
  );
}

function scenarioRiskTone(probability) {
  if (probability < 0.10) return "approve";
  if (probability < 0.45) return "review";
  return "reject";
}

function ScenarioComposition({ scenario }) {
  const total = scenario.approveCount + scenario.reviewCount + scenario.rejectCount;
  const segments = [
    ["approve", scenario.approveCount],
    ["review", scenario.reviewCount],
    ["reject", scenario.rejectCount],
  ];
  return (
    <div className="scenario-list-composition" aria-label={`${scenario.scenarioName} decision composition`}>
      {segments.map(([tone, count]) => <span className={`scenario-composition__${tone}`} style={{ width: `${portfolioPercent(count, total)}%` }} key={tone} />)}
    </div>
  );
}

function ScenarioListSkeleton() {
  return (
    <section className="dashboard-card scenario-list-card" aria-label="Loading macro scenarios" aria-busy="true">
      <div className="scenario-table-wrap">
        <table className="scenario-table scenario-table--skeleton"><thead><tr><th>Scenario Name</th><th>Type</th><th>Macro Multiplier</th><th>Portfolio Avg. Adjusted PD</th><th>Decision Composition</th><th>Last Modified</th><th>Actions</th></tr></thead>
          <tbody>{Array.from({ length: 5 }, (_, index) => <tr key={index}>{Array.from({ length: 7 }, (__, cell) => <td key={cell}><span className={`skeleton-line skeleton-line--${cell}`} /></td>)}</tr>)}</tbody>
        </table>
      </div>
    </section>
  );
}

function MacroScenariosPage() {
  const navigate = useNavigate();
  const [scenarios, setScenarios] = useState(null);
  const [dataState, setDataState] = useState("loading");
  const [requestError, setRequestError] = useState("");
  const [reloadKey, setReloadKey] = useState(0);
  const [actionState, setActionState] = useState({ pending: null, message: "", error: "" });

  useEffect(() => {
    const controller = new AbortController();
    setDataState("loading");
    setRequestError("");
    fetchScenarioList({ signal: controller.signal }).then((payload) => {
      setScenarios(payload);
      setDataState("live");
    }).catch((error) => {
      if (error.name !== "AbortError") {
        setScenarios(null);
        setRequestError(error.message);
        setDataState("error");
      }
    });
    return () => controller.abort();
  }, [reloadKey]);

  async function duplicateCustomScenario(id) {
    setActionState({ pending: `duplicate-${id}`, message: "", error: "" });
    try {
      const duplicate = await duplicateScenario(id);
      navigate(`/macro-scenarios/custom/${duplicate.scenarioId}`);
    } catch (error) {
      setActionState({ pending: null, message: "", error: error.message });
    }
  }

  async function archiveCustomScenario(id, name) {
    if (!window.confirm(`Archive “${name}”? It will disappear from active scenarios but remain available to existing references.`)) return;
    setActionState({ pending: `delete-${id}`, message: "", error: "" });
    try {
      await archiveScenario(id);
      setScenarios((current) => current?.filter((scenario) => scenario.scenario !== `custom-${id}`));
      setActionState({ pending: null, message: `${name} was archived.`, error: "" });
    } catch (error) {
      setActionState({ pending: null, message: "", error: error.message });
    }
  }

  const header = <div className="page-heading-row scenario-page-heading"><div><h1 id="macro-scenarios-title">Macro Scenarios</h1><p>Manage the macro assumptions used across Portfolio Overview and Customer Detail.</p></div><button type="button" className="primary-button" onClick={() => navigate("/macro-scenarios/new")}><Plus size={17} weight="bold" aria-hidden="true" />New Scenario</button></div>;
  if (dataState === "loading" && !scenarios) return <section className="page scenario-list-page" aria-labelledby="macro-scenarios-title">{header}<ScenarioListSkeleton /></section>;
  if (dataState === "error" || !scenarios) return <section className="page scenario-list-page" aria-labelledby="macro-scenarios-title">{header}<DataStateCard title="Macro scenarios unavailable" message={requestError || "The backend did not return scenario data."} onRetry={() => setReloadKey((value) => value + 1)} /></section>;

  return (
    <section className="page scenario-list-page" aria-labelledby="macro-scenarios-title">
      {header}
      <span className="sr-only" role="status" aria-live="polite">Five System Default scenarios loaded from the backend.</span>
      {(actionState.message || actionState.error) && <p className={actionState.error ? "scenario-action-message scenario-action-message--error" : "scenario-action-message"} role="status">{actionState.error || actionState.message}</p>}
      <section className="dashboard-card scenario-list-card" aria-label="Macro scenario list">
        <div className="scenario-table-wrap"><table className="scenario-table"><thead><tr><th>Scenario Name</th><th>Type</th><th>Macro Multiplier</th><th>Portfolio Avg. Adjusted PD</th><th>Decision Composition</th><th>Last Modified</th><th>Actions</th></tr></thead>
          <tbody>{scenarios.map((scenario) => { const custom = scenario.scenarioType === "custom"; const customId = custom ? Number(scenario.scenario.replace("custom-", "")) : null; return <tr key={scenario.scenario} className={custom ? "scenario-row--interactive" : ""} onClick={(event) => { if (custom && !event.target.closest("button")) navigate(`/macro-scenarios/custom/${customId}`); }}>
            <td>{custom ? <button type="button" className="scenario-name-link" onClick={() => navigate(`/macro-scenarios/custom/${customId}`)}>{scenario.scenarioName}</button> : <strong>{scenario.scenarioName}</strong>}</td>
            <td><span className={`scenario-type-badge${custom ? " scenario-type-badge--custom" : ""}`}>{custom ? "Custom" : "System Default"}</span></td>
            <td>{scenario.calculationPending ? "—" : `${scenario.macroMultiplier.toFixed(2)}x`}</td>
            <td>{scenario.calculationPending ? <span className="scenario-pending">Pending calculation</span> : <strong className={`scenario-pd scenario-pd--${scenarioRiskTone(scenario.avgDefaultProbability)}`}>{percentFromProbability(scenario.avgDefaultProbability).toFixed(2)}%</strong>}</td>
            <td>{scenario.calculationPending ? "—" : <ScenarioComposition scenario={scenario} />}</td>
            <td>{scenario.lastModifiedAt || "—"}</td>
            <td><div className="scenario-actions" aria-label={`${scenario.scenarioName} actions`}><button type="button" disabled={!custom || actionState.pending != null} onClick={() => custom && navigate(`/macro-scenarios/custom/${customId}`)} title={custom ? "Edit scenario" : "System Defaults are read-only"} aria-label={`Edit ${scenario.scenarioName}`}><PencilSimple size={17} /></button><button type="button" disabled={!custom || actionState.pending != null} onClick={() => custom && duplicateCustomScenario(customId)} title={custom ? "Duplicate scenario" : "System Defaults are read-only"} aria-label={`Duplicate ${scenario.scenarioName}`}><Copy size={17} /></button><button type="button" disabled={!custom || actionState.pending != null} onClick={() => custom && archiveCustomScenario(customId, scenario.scenarioName)} title={custom ? "Archive scenario" : "System Default scenarios cannot be deleted"} aria-label={`Delete ${scenario.scenarioName}`}><Trash size={17} /></button></div></td>
          </tr>; })}</tbody>
        </table></div>
      </section>
    </section>
  );
}

const emptyScenarioForm = { scenarioName: "", unemploymentRate: "", gdpGrowthYoy: "", inflationYoy: "", fedFundsRate: "", yieldCurve10y2y: "", macroRegime: "" };
const scenarioFields = [
  ["unemploymentRate", "Unemployment Rate (U3)", "%"], ["gdpGrowthYoy", "GDP Growth (YoY)", "%"],
  ["inflationYoy", "Inflation (YoY)", "%"], ["fedFundsRate", "Fed Funds Rate", "%"],
  ["yieldCurve10y2y", "Yield Curve (10Y–2Y)", "%"],
];

function validateScenarioForm(form) {
  const errors = {};
  if (!form.scenarioName.trim()) errors.scenarioName = "Scenario name is required.";
  scenarioFields.forEach(([field, label]) => { if (form[field] === "" || !Number.isFinite(Number(form[field]))) errors[field] = `${label} must be a number.`; });
  if (!form.macroRegime) errors.macroRegime = "Macro regime is required.";
  return errors;
}

function MacroScenarioEditorPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const creating = id == null;
  const [form, setForm] = useState(emptyScenarioForm);
  const [regimes, setRegimes] = useState([]);
  const [status, setStatus] = useState("loading");
  const [errors, setErrors] = useState({});
  const [message, setMessage] = useState("");
  const [preview, setPreview] = useState(null);
  const [previewStatus, setPreviewStatus] = useState("idle");
  const [previewError, setPreviewError] = useState("");
  const [previewRetry, setPreviewRetry] = useState(0);

  useEffect(() => {
    const controller = new AbortController();
    Promise.all([fetchScenarioEditorOptions({ signal: controller.signal }), creating ? Promise.resolve(null) : fetchScenarioEditor(Number(id), { signal: controller.signal })])
      .then(([options, scenario]) => { setRegimes(options); setForm(scenario ? Object.fromEntries(Object.keys(emptyScenarioForm).map((key) => [key, String(scenario[key])])) : { ...emptyScenarioForm, macroRegime: options[0] }); setStatus("ready"); })
      .catch((error) => { if (error.name !== "AbortError") { setMessage(error.message); setStatus("error"); } });
    return () => controller.abort();
  }, [creating, id]);

  useEffect(() => {
    if (status !== "ready") return undefined;
    const values = Object.fromEntries(scenarioFields.map(([field]) => [field, Number(form[field])]));
    if (scenarioFields.some(([field]) => form[field] === "" || !Number.isFinite(values[field]))) {
      setPreview(null); setPreviewStatus("idle"); setPreviewError(""); return undefined;
    }
    const controller = new AbortController();
    const timer = window.setTimeout(() => {
      setPreviewStatus("loading"); setPreviewError("");
      previewScenario(values, { signal: controller.signal })
        .then((payload) => { setPreview(payload); setPreviewStatus("ready"); })
        .catch((error) => { if (error.name !== "AbortError") { setPreviewError(error.message); setPreviewStatus("error"); } });
    }, 400);
    return () => { window.clearTimeout(timer); controller.abort(); };
  }, [form.unemploymentRate, form.gdpGrowthYoy, form.inflationYoy, form.fedFundsRate, form.yieldCurve10y2y, previewRetry, status]);

  const update = (field, value) => { setForm((current) => ({ ...current, [field]: value })); setErrors((current) => ({ ...current, [field]: undefined })); setMessage(""); };
  async function submit(event) {
    event.preventDefault();
    const nextErrors = validateScenarioForm(form); setErrors(nextErrors); if (Object.keys(nextErrors).length) return;
    setStatus("saving"); setMessage("");
    try {
      const payload = await saveScenario(creating ? null : Number(id), { scenarioName: form.scenarioName.trim(), ...Object.fromEntries(scenarioFields.map(([field]) => [field, Number(form[field])])), macroRegime: form.macroRegime });
      setStatus("ready"); setMessage("Scenario saved."); if (creating) navigate(`/macro-scenarios/custom/${payload.scenarioId}`, { replace: true });
    } catch (error) { setStatus("ready"); setMessage(error.message); }
  }

  async function duplicateCurrentScenario() {
    if (creating) return;
    setStatus("duplicating"); setMessage("");
    try {
      const duplicate = await duplicateScenario(Number(id));
      navigate(`/macro-scenarios/custom/${duplicate.scenarioId}`);
    } catch (error) { setStatus("ready"); setMessage(error.message); }
  }

  async function archiveCurrentScenario() {
    if (creating || !window.confirm(`Archive “${form.scenarioName}”? It will disappear from active scenarios but remain available to existing references.`)) return;
    setStatus("deleting"); setMessage("");
    try {
      await archiveScenario(Number(id));
      navigate("/macro-scenarios", { replace: true });
    } catch (error) { setStatus("ready"); setMessage(error.message); }
  }

  if (status === "loading") return <DataStateCard kind="loading" title="Loading scenario editor" message="Requesting scenario inputs from the Caliper backend." />;
  if (status === "error") return <DataStateCard title="Scenario editor unavailable" message={message} onRetry={() => navigate("/macro-scenarios")} />;
  const previewDistribution = preview ? [
    { recommendation: "Approve", customerCount: preview.approveCount, percentagePointDelta: preview.approveDeltaPp },
    { recommendation: "Review", customerCount: preview.reviewCount, percentagePointDelta: preview.reviewDeltaPp },
    { recommendation: "Reject", customerCount: preview.rejectCount, percentagePointDelta: preview.rejectDeltaPp },
  ] : [];
  return <section className="page scenario-editor-page" aria-labelledby="scenario-editor-title">
    <nav className="detail-breadcrumb" aria-label="Breadcrumb"><button type="button" onClick={() => navigate("/macro-scenarios")}><CaretLeft size={17} />Macro Scenarios</button><span>/</span><span>{creating ? "New Scenario" : form.scenarioName}</span></nav>
    <form onSubmit={submit}><div className="scenario-editor-heading"><div className="scenario-name-field"><label htmlFor="scenario-name">Scenario name</label><input id="scenario-name" value={form.scenarioName} onChange={(event) => update("scenarioName", event.target.value)} aria-invalid={Boolean(errors.scenarioName)} /><span className="scenario-type-badge scenario-type-badge--custom">Custom</span>{errors.scenarioName && <small>{errors.scenarioName}</small>}</div><div className="scenario-editor-actions"><button type="button" className="secondary-button" disabled={creating || status !== "ready"} onClick={duplicateCurrentScenario}>{status === "duplicating" ? "Duplicating…" : "Duplicate"}</button><button type="button" className="secondary-button secondary-button--danger" disabled={creating || status !== "ready"} onClick={archiveCurrentScenario}>{status === "deleting" ? "Archiving…" : "Delete"}</button><button type="submit" className="primary-button" disabled={status !== "ready"}>{status === "saving" ? "Saving…" : "Save"}</button></div></div>
      <section className="dashboard-card scenario-input-card" aria-labelledby="scenario-input-title"><div><h2 id="scenario-input-title">Macro Assumption Inputs</h2><p>Define the economic conditions for this private scenario.</p></div><div className="scenario-input-grid">{scenarioFields.map(([field, label, suffix]) => <label key={field}><span>{label}</span><div className="scenario-number-input"><input type="number" step="any" value={form[field]} onChange={(event) => update(field, event.target.value)} aria-invalid={Boolean(errors[field])} /><em>{suffix}</em></div>{errors[field] && <small>{errors[field]}</small>}</label>)}<label><span>Macro Regime</span><select value={form.macroRegime} onChange={(event) => update("macroRegime", event.target.value)}>{regimes.map((regime) => <option key={regime}>{regime}</option>)}</select>{errors.macroRegime && <small>{errors.macroRegime}</small>}</label></div>{message && <p className={message === "Scenario saved." ? "form-success" : "form-error"} role="status">{message}</p>}</section>
      <section className="dashboard-card scenario-preview-card" aria-labelledby="scenario-preview-title">
        <div className="card-heading-row"><div><h2 id="scenario-preview-title">Live Portfolio Preview</h2><p>Calculated by the backend from the current customer portfolio.</p></div>{previewStatus === "loading" && <span className="preview-loading" role="status">Recalculating…</span>}</div>
        {previewStatus === "idle" && <div className="preview-empty">Enter all five macro inputs to calculate the portfolio impact.</div>}
        {previewStatus === "error" && <div className="preview-error" role="alert"><span>{previewError}</span><button type="button" className="secondary-button" onClick={() => setPreviewRetry((value) => value + 1)}>Retry preview</button></div>}
        {preview && <div className={previewStatus === "loading" ? "preview-content preview-content--loading" : "preview-content"} aria-busy={previewStatus === "loading"}>
          <div className="preview-kpis"><div><span>Macro Multiplier</span><strong>{preview.macroMultiplier.toFixed(2)}x</strong><small>Macro score {preview.macroScore.toFixed(2)}</small></div><div><span>Portfolio Avg. Adjusted PD</span><strong>{percentFromProbability(preview.avgDefaultProbability).toFixed(2)}%</strong><small>{numberFormatter.format(preview.totalCustomers)} customers analyzed</small></div></div>
          <RecommendationDistributionVisual distribution={previewDistribution} interactive={false} />
        </div>}
      </section>
    </form>
  </section>;
}

function StubPage() {
  const location = useLocation();
  const title = pageNames[location.pathname] || "Page not found";

  return (
    <section className="page stub-page" aria-labelledby="stub-title">
      <p className="eyebrow">Caliper workspace</p>
      <h1 id="stub-title">{title}</h1>
      <div className="placeholder-card empty-state">
        <div className="empty-state-icon"><FileText size={26} weight="regular" aria-hidden="true" /></div>
        <h2>{`${title} is ready for its build phase`}</h2>
        <p>The application shell and navigation are working. This screen remains intentionally empty until its specified phase.</p>
      </div>
    </section>
  );
}

function SettingsPage() {
  const [profile, setProfile] = useState(null);
  const [state, setState] = useState("loading");
  const [error, setError] = useState("");
  const [retryKey, setRetryKey] = useState(0);

  useEffect(() => {
    const controller = new AbortController();
    setState("loading"); setError("");
    fetchProfile({ signal: controller.signal })
      .then((payload) => { setProfile(payload); setState("ready"); })
      .catch((requestError) => { if (requestError.name !== "AbortError") { setError(requestError.message); setState("error"); } });
    return () => controller.abort();
  }, [retryKey]);

  const header = <div className="page-heading-row"><div><h1 id="settings-title">Settings</h1><p>Account and workspace configuration.</p></div></div>;
  if (state === "loading") return <section className="page settings-page" aria-labelledby="settings-title">{header}<DataStateCard kind="loading" title="Loading profile" message="Requesting your authenticated account from the Caliper backend." /></section>;
  if (state === "error" || !profile) return <section className="page settings-page" aria-labelledby="settings-title">{header}<DataStateCard title="Profile unavailable" message={error || "The backend did not return an account profile."} onRetry={() => setRetryKey((value) => value + 1)} /></section>;

  const initials = profile.email.split("@")[0].slice(0, 2).toUpperCase();
  const formattedRole = profile.role.charAt(0) + profile.role.slice(1).toLowerCase();
  return <section className="page settings-page" aria-labelledby="settings-title">
    {header}
    <div className="settings-layout">
      <nav className="settings-subnav" aria-label="Settings sections"><span className="settings-subnav__active">Profile</span><span aria-disabled="true">Notifications</span><span aria-disabled="true">Team &amp; Permissions</span><span aria-disabled="true">Data Dictionary</span></nav>
      <section className="dashboard-card profile-settings-card" aria-labelledby="profile-settings-title">
        <div><h2 id="profile-settings-title">Profile</h2><p>Your identity and access details come directly from the authenticated account record.</p></div>
        <div className="profile-summary"><span className="avatar settings-avatar" aria-hidden="true">{initials}</span><div><strong>{profile.email}</strong><span className={`account-status${profile.active ? " account-status--active" : ""}`}><i aria-hidden="true" />{profile.active ? "Active account" : "Inactive account"}</span></div></div>
        <dl className="profile-detail-list"><div><dt>Name</dt><dd>Not available</dd><small>The current account schema does not store a profile name.</small></div><div><dt>Email</dt><dd>{profile.email}</dd></div><div><dt>Role</dt><dd><span className="role-badge">{formattedRole}</span></dd></div><div><dt>Account status</dt><dd>{profile.active ? "Active" : "Inactive"}</dd></div></dl>
      </section>
    </div>
  </section>;
}

function formatAlertTime(value) {
  return new Intl.DateTimeFormat("en-US", { month: "short", day: "numeric", year: "numeric", hour: "numeric", minute: "2-digit" }).format(new Date(value));
}

function MonitoringPage() {
  const [severity, setSeverity] = useState("all");
  const [overview, setOverview] = useState(null);
  const [state, setState] = useState("loading");
  const [error, setError] = useState("");
  const [reloadKey, setReloadKey] = useState(0);
  const [pendingAlert, setPendingAlert] = useState(null);

  useEffect(() => {
    const controller = new AbortController();
    setState("loading"); setError("");
    fetchMonitoringOverview({ severity, signal: controller.signal })
      .then((payload) => { setOverview(payload); setState("ready"); })
      .catch((requestError) => { if (requestError.name !== "AbortError") { setOverview(null); setError(requestError.message); setState("error"); } });
    return () => controller.abort();
  }, [severity, reloadKey]);

  async function acknowledge(alertId) {
    setPendingAlert(alertId);
    try {
      await acknowledgeMonitoringAlert(alertId);
      setReloadKey((value) => value + 1);
      window.dispatchEvent(new Event("caliper:alerts-changed"));
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setPendingAlert(null);
    }
  }

  const header = <div className="page-heading-row monitoring-heading"><div><h1 id="monitoring-title">Monitoring</h1><p>Operational alerts for portfolio data and risk pipelines.</p></div><label className="severity-filter"><span>Alert Severity</span><select value={severity} onChange={(event) => setSeverity(event.target.value)}><option value="all">All severities</option><option value="critical">Critical</option><option value="warning">Warning</option><option value="info">Info</option></select></label></div>;
  if (state === "loading" && !overview) return <section className="page monitoring-page" aria-labelledby="monitoring-title">{header}<DataStateCard kind="loading" title="Loading monitoring alerts" message="Requesting persisted alerts from the Caliper backend." /></section>;
  if (state === "error" || !overview) return <section className="page monitoring-page" aria-labelledby="monitoring-title">{header}<DataStateCard title="Monitoring unavailable" message={error || "The backend did not return monitoring alerts."} onRetry={() => setReloadKey((value) => value + 1)} /></section>;

  return <section className="page monitoring-page" aria-labelledby="monitoring-title">
    {header}
    <div className="monitoring-kpis" aria-label="Open alert summary">
      <KpiCard icon={Warning} tone="critical" label="Critical" value={overview.summary.critical} subtext="Open alerts" />
      <KpiCard icon={Warning} tone="review" label="Warning" value={overview.summary.warning} subtext="Open alerts" />
      <KpiCard icon={Info} tone="info" label="Info" value={overview.summary.info} subtext="Open alerts" />
    </div>
    <section className="monitoring-feed" aria-labelledby="alert-feed-title">
      <div className="monitoring-feed-heading"><div><h2 id="alert-feed-title">Alert feed</h2><p>Open and acknowledged signals, most recent first.</p></div><span>{overview.alerts.length} {overview.alerts.length === 1 ? "alert" : "alerts"} shown</span></div>
      {error && <p className="monitoring-inline-error" role="alert">{error}</p>}
      {overview.alerts.length === 0 ? <div className="dashboard-card monitoring-empty"><CheckSquare size={30} aria-hidden="true" /><strong>No alerts for this severity</strong><span>The backend has no open or acknowledged alerts matching this filter.</span></div> : overview.alerts.map((alert) => <article className={`dashboard-card monitoring-alert monitoring-alert--${alert.severity}`} key={alert.alertId}>
        <i className="monitoring-alert-rail" aria-hidden="true" />
        <div className="monitoring-alert-copy"><div><span className={`alert-severity alert-severity--${alert.severity}`}>{alert.severity}</span><span className={`alert-status alert-status--${alert.status}`}>{alert.status}</span></div><h3>{alert.title}</h3><p>{alert.description}</p><div className="monitoring-alert-footer"><small>{formatAlertTime(alert.detectedAt)} · {alert.sourceType.replaceAll("_", " ")}</small>{alert.status !== "open" && <span className="acknowledged-by"><CheckSquare size={14} aria-hidden="true" />Acknowledged{alert.acknowledgedBy ? ` by ${alert.acknowledgedBy}` : ""}</span>}</div></div>
        {alert.status === "open" && <button type="button" className="secondary-button acknowledge-button" disabled={pendingAlert === alert.alertId} onClick={() => acknowledge(alert.alertId)}><CheckSquare size={17} aria-hidden="true" />{pendingAlert === alert.alertId ? "Acknowledging…" : "Acknowledge"}</button>}
      </article>)}
    </section>
  </section>;
}

function displayModelName(value) {
  return value.split("_").map((part) => part.charAt(0).toUpperCase() + part.slice(1)).join(" ");
}

function ModelsPage() {
  const navigate = useNavigate();
  const [models, setModels] = useState(null);
  const [state, setState] = useState("loading");
  const [error, setError] = useState("");
  const [reloadKey, setReloadKey] = useState(0);

  useEffect(() => {
    const controller = new AbortController();
    setState("loading"); setError("");
    fetchModelSummaries({ signal: controller.signal })
      .then((payload) => { setModels(payload); setState("ready"); })
      .catch((requestError) => { if (requestError.name !== "AbortError") { setModels(null); setError(requestError.message); setState("error"); } });
    return () => controller.abort();
  }, [reloadKey]);

  const header = <div className="page-heading-row"><div><h1 id="models-title">Models</h1><p>Governance and validation metrics for deployed probability-of-default models.</p></div>{models && <span>{models.length} {models.length === 1 ? "model" : "models"}</span>}</div>;
  if (state === "loading" && !models) return <section className="page models-page" aria-labelledby="models-title">{header}<DataStateCard kind="loading" title="Loading model governance" message="Requesting training metrics and pipeline metadata from the Caliper backend." /></section>;
  if (state === "error" || !models) return <section className="page models-page" aria-labelledby="models-title">{header}<DataStateCard title="Model governance unavailable" message={error || "The backend did not return model metrics."} onRetry={() => setReloadKey((value) => value + 1)} /></section>;

  return <section className="page models-page" aria-labelledby="models-title">
    {header}
    <section className="dashboard-card model-list-card" aria-label="Model governance list">
      {models.length === 0 ? <div className="table-empty-state"><Graph size={28} aria-hidden="true" /><strong>No model metrics available</strong><span>The backend did not find any validated training output.</span></div> : <div className="model-table-wrap"><table className="model-table"><thead><tr><th>Model Name</th><th>Version</th><th>Status</th><th>AUC</th><th>KS Statistic</th><th>Last Validated</th><th>Population Stability Index (PSI)</th></tr></thead><tbody>{models.map((model) => <tr key={model.modelId} role="link" tabIndex={0} onClick={() => navigate(`/models/${model.modelId}`)} onKeyDown={(event) => { if (event.key === "Enter" || event.key === " ") navigate(`/models/${model.modelId}`); }}><td><strong>{displayModelName(model.modelName)}</strong><small>{model.modelName}</small></td><td><code>{model.version}</code></td><td><span className={`model-status model-status--${model.status.toLowerCase()}`}>{model.status}</span></td><td><strong className="model-metric">{model.auc.toFixed(3)}</strong></td><td>{model.ksStatistic == null ? <span className="metric-unavailable">—</span> : model.ksStatistic.toFixed(3)}</td><td>{new Intl.DateTimeFormat("en-US", { month: "short", day: "numeric", year: "numeric" }).format(new Date(model.lastValidatedAt))}</td><td>{model.populationStabilityIndex == null ? <span className="metric-unavailable">—</span> : model.populationStabilityIndex.toFixed(3)}</td></tr>)}</tbody></table></div>}
      <footer className="model-data-note"><Info size={16} aria-hidden="true" /><span>AUC is read from the latest training output. Version and validation date come from the latest completed pipeline run. KS and PSI remain blank until the pipeline produces them.</span></footer>
    </section>
  </section>;
}

function CalibrationChart({ points }) {
  const chartPoints = points.map((point) => `${40 + point.meanPredictedProbability * 420},${210 - point.actualDefaultRate * 170}`).join(" ");
  return <div className="calibration-chart"><svg viewBox="0 0 500 240" role="img" aria-label="Predicted probability compared with actual default rate"><line className="calibration-grid" x1="40" y1="210" x2="460" y2="40" /><line className="chart-axis" x1="40" y1="210" x2="460" y2="210" /><line className="chart-axis" x1="40" y1="210" x2="40" y2="40" /><polyline className="calibration-series" points={chartPoints} />{points.map((point) => <circle key={point.binIndex} className="calibration-point" cx={40 + point.meanPredictedProbability * 420} cy={210 - point.actualDefaultRate * 170} r="5"><title>{`${(point.meanPredictedProbability * 100).toFixed(1)}% predicted, ${(point.actualDefaultRate * 100).toFixed(1)}% actual, ${numberFormatter.format(point.sampleCount)} accounts`}</title></circle>)}<text x="35" y="226">0%</text><text x="445" y="226">100%</text><text x="12" y="214">0%</text><text x="4" y="44">100%</text><text className="axis-title" x="205" y="238">Predicted probability</text><text className="axis-title" transform="rotate(-90 10 150)" x="10" y="150">Actual rate</text></svg><div className="chart-legend"><span><i className="legend-line legend-line--ideal" />Perfect calibration</span><span><i className="legend-line" />Observed calibration</span></div></div>;
}

function ModelDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [detail, setDetail] = useState(null);
  const [state, setState] = useState("loading");
  const [error, setError] = useState("");
  const [reloadKey, setReloadKey] = useState(0);
  useEffect(() => {
    const controller = new AbortController();
    setState("loading"); setError("");
    fetchModelDetail(id, { signal: controller.signal }).then((payload) => { setDetail(payload); setState("ready"); }).catch((requestError) => { if (requestError.name !== "AbortError") { setDetail(null); setError(requestError.message); setState("error"); } });
    return () => controller.abort();
  }, [id, reloadKey]);
  if (state === "loading") return <DataStateCard kind="loading" title="Loading model detail" message="Requesting validation artifacts from the Caliper backend." />;
  if (state === "error" || !detail) return <DataStateCard title="Model detail unavailable" message={error || "The backend did not return model detail."} onRetry={() => setReloadKey((value) => value + 1)} />;
  const { summary, performance, calibration, featureImportance, versions } = detail;
  const metrics = [["ROC AUC", performance.rocAuc], ["Average Precision", performance.averagePrecision], ["Accuracy", performance.accuracy], ["Precision", performance.precision], ["Recall", performance.recall], ["F1", performance.f1]];
  const maxImportance = Math.max(...featureImportance.map((item) => item.importance), 1);
  return <section className="page model-detail-page" aria-labelledby="model-detail-title">
    <nav className="detail-breadcrumb" aria-label="Breadcrumb"><button type="button" onClick={() => navigate("/models")}><CaretLeft size={17} />Models</button><span>/</span><span>{displayModelName(summary.modelName)}</span></nav>
    <div className="model-detail-heading"><div><div><h1 id="model-detail-title">{displayModelName(summary.modelName)}</h1><span className="model-status model-status--active">{summary.status}</span></div><p><code>{summary.version}</code> · Validated {new Intl.DateTimeFormat("en-US", { month: "long", day: "numeric", year: "numeric" }).format(new Date(summary.lastValidatedAt))}</p></div><div className="model-threshold"><span>Decision threshold</span><strong>{performance.decisionThreshold.toFixed(2)}</strong></div></div>
    <section className="dashboard-card model-performance-card"><div className="card-heading-row"><div><h2>Current Validation Snapshot</h2><p>Measured on the latest exported test evaluation.</p></div><span>CV AUC {performance.crossValidatedRocAuc.toFixed(3)} ± {performance.crossValidatedRocAucStd.toFixed(3)}</span></div><div className="model-metric-grid">{metrics.map(([label, value]) => <div key={label}><span>{label}</span><strong>{value.toFixed(3)}</strong></div>)}</div><div className="model-quality-footer"><span>Brier score <strong>{performance.brierScore.toFixed(3)}</strong></span><span>Expected calibration error <strong>{performance.expectedCalibrationError.toFixed(3)}</strong></span></div></section>
    <div className="model-analysis-grid"><section className="dashboard-card calibration-card"><div><h2>Calibration</h2><p>Predicted probability compared with observed defaults by probability bin.</p></div>{calibration.length ? <CalibrationChart points={calibration} /> : <div className="table-empty-state"><span>No calibration output is available.</span></div>}</section><section className="dashboard-card feature-importance-card"><div><h2>Feature Importance</h2><p>Top drivers from the trained Gradient Boosting model.</p></div><div className="feature-list">{featureImportance.slice(0, 10).map((item) => <div key={item.feature}><div><span>{displayModelName(item.feature)}</span><strong>{(item.importance * 100).toFixed(1)}%</strong></div><i><b style={{ width: `${(item.importance / maxImportance) * 100}%` }} /></i></div>)}</div></section></div>
    <section className="dashboard-card model-version-card"><div><h2>Pipeline Version History</h2><p>Completed model-scoring runs, newest first.</p></div><div className="version-table-wrap"><table><thead><tr><th>Version</th><th>Pipeline Model</th><th>Status</th><th>Completed</th></tr></thead><tbody>{versions.map((version) => <tr key={version.version}><td><code>{version.version}</code></td><td>{version.pipelineModelName}</td><td><span className="pipeline-status">{version.pipelineStatus}</span></td><td>{new Intl.DateTimeFormat("en-US", { month: "short", day: "numeric", year: "numeric", hour: "numeric", minute: "2-digit" }).format(new Date(version.completedAt))}</td></tr>)}</tbody></table></div></section>
  </section>;
}

function ReportsPage() {
  const today = new Date().toISOString().slice(0, 10);
  const thirtyDaysAgo = new Date(Date.now() - 30 * 86400000).toISOString().slice(0, 10);
  const [reports, setReports] = useState([]);
  const [state, setState] = useState("loading");
  const [message, setMessage] = useState("");
  const [showForm, setShowForm] = useState(false);
  const [busyId, setBusyId] = useState(null);
  const [form, setForm] = useState({ reportType: "portfolio_summary", dateFrom: thirtyDaysAgo, dateTo: today });
  const [retryKey, setRetryKey] = useState(0);

  useEffect(() => {
    const controller = new AbortController();
    setState("loading"); setMessage("");
    fetchReports({ signal: controller.signal })
      .then((payload) => { setReports(payload); setState("ready"); })
      .catch((error) => { if (error.name !== "AbortError") { setMessage(error.message); setState("error"); } });
    return () => controller.abort();
  }, [retryKey]);

  async function generate(event) {
    event.preventDefault(); setState("generating"); setMessage("");
    try {
      const report = await createReport(form);
      setReports((current) => [report, ...current]); setState("ready"); setShowForm(false);
    } catch (error) { setMessage(error.message); setState("ready"); }
  }

  async function download(report) {
    setBusyId(`download-${report.reportId}`); setMessage("");
    try { await downloadReport(report); } catch (error) { setMessage(error.message); }
    setBusyId(null);
  }

  async function rerun(report) {
    setBusyId(`rerun-${report.reportId}`); setMessage("");
    try { const created = await rerunReport(report.reportId); setReports((current) => [created, ...current]); }
    catch (error) { setMessage(error.message); }
    setBusyId(null);
  }

  const header = <div className="page-heading-row"><div><h1 id="reports-title">Reports</h1><p>Generate and download consistent portfolio and model-governance outputs.</p></div><button type="button" className="primary-button" onClick={() => setShowForm((value) => !value)}><Plus size={18} />{showForm ? "Close" : "Create Report"}</button></div>;
  if (state === "loading") return <section className="page reports-page" aria-labelledby="reports-title">{header}<DataStateCard kind="loading" title="Loading reports" message="Requesting saved reports from the Caliper backend." /></section>;
  if (state === "error") return <section className="page reports-page" aria-labelledby="reports-title">{header}<DataStateCard title="Reports unavailable" message={message} onRetry={() => setRetryKey((value) => value + 1)} /></section>;

  return <section className="page reports-page" aria-labelledby="reports-title">
    {header}
    {showForm && <form className="dashboard-card report-create-card" onSubmit={generate}>
      <div><h2>Create Report</h2><p>Reports are generated on demand as PDF files and shared across this workspace.</p></div>
      <div className="report-form-grid"><label><span>Report type</span><select value={form.reportType} onChange={(event) => setForm({ ...form, reportType: event.target.value })}><option value="portfolio_summary">Portfolio Summary</option><option value="model_performance">Model Performance</option></select></label><label><span>Date from</span><input type="date" value={form.dateFrom} max={form.dateTo} onChange={(event) => setForm({ ...form, dateFrom: event.target.value })} required /></label><label><span>Date to</span><input type="date" value={form.dateTo} min={form.dateFrom} onChange={(event) => setForm({ ...form, dateTo: event.target.value })} required /></label><button type="submit" className="primary-button" disabled={state === "generating"}>{state === "generating" ? "Generating…" : "Generate PDF"}</button></div>
    </form>}
    {message && <p className="form-error" role="alert">{message}</p>}
    <section className="dashboard-card reports-table-card" aria-labelledby="saved-reports-title"><div className="card-heading-row"><div><h2 id="saved-reports-title">Saved Reports</h2><p>Workspace reports, most recently generated first.</p></div><span className="report-format-badge">PDF</span></div>
      {reports.length === 0 ? <div className="reports-empty"><FileText size={30} /><h3>No reports generated yet</h3><p>Create the first on-demand report for this workspace.</p></div> : <div className="table-scroll"><table className="customer-table reports-table"><thead><tr><th>Report Name</th><th>Type</th><th>Schedule</th><th>Reporting Period</th><th>Last Generated</th><th>Actions</th></tr></thead><tbody>{reports.map((report) => <tr key={report.reportId}><td><strong>{report.reportName}</strong><small>{report.fileName}</small></td><td>{report.reportType === "portfolio_summary" ? "Portfolio Summary" : "Model Performance"}</td><td><span className="report-schedule-badge">On-demand</span></td><td>{new Date(`${report.dateFrom}T00:00:00`).toLocaleDateString()} – {new Date(`${report.dateTo}T00:00:00`).toLocaleDateString()}</td><td>{new Date(report.lastGeneratedAt).toLocaleString()}</td><td><div className="report-actions"><button type="button" className="secondary-button" onClick={() => download(report)} disabled={busyId !== null}><DownloadSimple size={16} />{busyId === `download-${report.reportId}` ? "Downloading…" : "Download"}</button><button type="button" className="text-action" onClick={() => rerun(report)} disabled={busyId !== null}>{busyId === `rerun-${report.reportId}` ? "Running…" : "Re-run"}</button></div></td></tr>)}</tbody></table></div>}
    </section>
  </section>;
}

function LoginPage({ onAuthenticated }) {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [status, setStatus] = useState("idle");
  const [message, setMessage] = useState("");

  async function submit(event) {
    event.preventDefault();
    setStatus("loading");
    setMessage("");
    try {
      onAuthenticated(await login(email.trim(), password));
    } catch (error) {
      setMessage(error.message);
      setStatus("error");
    }
  }

  return (
    <main className="login-page">
      <section className="login-card" aria-labelledby="login-title">
        <Logo />
        <div><h1 id="login-title">Sign in to Caliper</h1><p>Dashboard values are loaded only from the authenticated backend.</p></div>
        <form onSubmit={submit}>
          <label>Email<input type="email" autoComplete="username" value={email} onChange={(event) => setEmail(event.target.value)} required /></label>
          <label>Password<input type="password" autoComplete="current-password" value={password} onChange={(event) => setPassword(event.target.value)} required /></label>
          {message && <p className="form-error" role="alert">{message}</p>}
          <button type="submit" className="primary-button" disabled={status === "loading"}>{status === "loading" ? "Signing in…" : "Sign in"}</button>
        </form>
      </section>
    </main>
  );
}

function AppShell({ user, onLogout }) {
  return (
    <div className="app-shell">
      <Sidebar />
      <div className="app-main">
        <TopBar user={user} onLogout={onLogout} />
        <main className="content">
          <Routes>
            <Route path="/" element={<PortfolioOverview />} />
            <Route path="/customers" element={<CustomersPage />} />
            <Route path="/customers/:id" element={<CustomerDetailPage />} />
            <Route path="/macro-scenarios" element={<MacroScenariosPage />} />
            <Route path="/macro-scenarios/new" element={<MacroScenarioEditorPage />} />
            <Route path="/macro-scenarios/custom/:id" element={<MacroScenarioEditorPage />} />
            <Route path="/models" element={<ModelsPage />} />
            <Route path="/models/:id" element={<ModelDetailPage />} />
            <Route path="/monitoring" element={<MonitoringPage />} />
            <Route path="/reports" element={<ReportsPage />} />
            <Route path="/settings" element={<SettingsPage />} />
            <Route path="*" element={<StubPage />} />
          </Routes>
        </main>
      </div>
    </div>
  );
}

export function App() {
  const [user, setUser] = useState(() => readStoredUser());

  useEffect(() => {
    const expireSession = () => setUser(null);
    window.addEventListener("caliper:auth-expired", expireSession);
    return () => window.removeEventListener("caliper:auth-expired", expireSession);
  }, []);

  function signOut() {
    logout();
    setUser(null);
  }

  return <BrowserRouter>{user ? <AppShell user={user} onLogout={signOut} /> : <LoginPage onAuthenticated={setUser} />}</BrowserRouter>;
}
