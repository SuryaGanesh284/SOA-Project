import { useState, useEffect } from 'react'
import { dashboardApi } from '../services/api.js'

export default function LandingPage({
  books = [],
  user,
  onEnterPortal,
  onSelectBook,
  onSignIn,
  onRegister,
  onSignOut,
  onDemoLogin,
}) {
  const [liveKpis, setLiveKpis] = useState(null)
  const [selectedCategory, setSelectedCategory] = useState('All')

  useEffect(() => {
    let ignore = false
    async function loadStats() {
      try {
        const kpiRes = await dashboardApi.getDashboardKpis()
        if (!ignore && kpiRes.data) {
          setLiveKpis(kpiRes.data)
        }
      } catch (err) {
        console.debug('Dashboard KPI lookup failed', err)
      }
    }
    loadStats()
    return () => {
      ignore = true
    }
  }, [])

  // Filter books for catalog showcase
  const categories = ['All', 'Computer Science', 'Distributed Systems', 'Software Engineering', 'Academic Productivity']
  const filteredBooks = selectedCategory === 'All'
    ? books.slice(0, 8)
    : books.filter((b) => {
        const cat = (b.category || b.groups?.[0] || '').toLowerCase()
        return cat.includes(selectedCategory.toLowerCase()) || (b.title || '').toLowerCase().includes(selectedCategory.toLowerCase())
      }).slice(0, 8)

  const titlesCount = liveKpis ? liveKpis.titles : books.length || 10
  const copiesCount = liveKpis ? liveKpis.copies : 12
  const activeLoansCount = liveKpis ? liveKpis.activeLoans : 2

  return (
    <div className="min-h-screen bg-canvas font-sans text-ink selection:bg-cyan selection:text-navy">
      {/* 1. Cohesive Header matching Archivalia Web UI */}
      <header className="sticky top-0 z-50 border-b border-slate-200/80 bg-white/95 backdrop-blur-md shadow-xs">
        <div className="mx-auto flex max-w-7xl items-center justify-between px-4 sm:px-6 lg:px-8 py-3.5">
          <div className="flex items-center gap-3">
            <span className="flex size-9 items-center justify-center rounded-xl bg-navy text-cyan font-black text-base shadow-xs">
              ✦
            </span>
            <div>
              <div className="flex items-center gap-2">
                <span className="text-base font-bold tracking-tight text-ink">ARCHIVALIA</span>
                <span className="rounded-full bg-field px-2.5 py-0.5 text-[10px] font-bold text-muted border border-slate-200">
                  PS038 E-Library
                </span>
              </div>
              <p className="text-[11px] text-muted hidden sm:block">Enterprise Academic Microservices Ecosystem</p>
            </div>
          </div>

          <nav className="hidden lg:flex items-center gap-6 text-xs font-semibold text-muted">
            <a href="#features" className="hover:text-ink transition">Core Features</a>
            <a href="#catalog" className="hover:text-ink transition">Live Catalog</a>
            <a href="#architecture" className="hover:text-ink transition">Ecosystem Matrix</a>
          </nav>

          <div className="flex items-center gap-3">
            {/* Live Microservice Indicator */}
            <div className="hidden sm:flex items-center gap-2 rounded-full border border-emerald-200 bg-emerald-50 px-3 py-1 text-[11px] font-semibold text-emerald-700">
              <span className="size-2 rounded-full bg-emerald-500 animate-pulse" />
              <span>6 Core Microservices Active</span>
            </div>

            {user ? (
              <div className="flex items-center gap-2 sm:gap-3">
                <button
                  type="button"
                  onClick={() => onEnterPortal(user.role === 'ADMIN' ? 'dashboard' : 'discover')}
                  className="rounded-xl bg-cyan px-4 py-2 text-xs font-bold text-navy shadow-xs hover:bg-cyan/90 transition"
                >
                  Dashboard ({user.name?.split(' ')[0] || 'User'})
                </button>
                <button
                  type="button"
                  onClick={onSignOut}
                  className="rounded-xl border border-slate-200 bg-field px-3 py-2 text-xs font-semibold text-muted hover:text-ink transition"
                >
                  Sign Out
                </button>
              </div>
            ) : (
              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={() => onSignIn?.()}
                  className="rounded-xl border border-slate-200 bg-white px-3.5 py-2 text-xs font-semibold text-ink shadow-2xs hover:bg-field transition"
                >
                  Sign In
                </button>
                <button
                  type="button"
                  onClick={() => onRegister?.()}
                  className="rounded-xl bg-navy px-4 py-2 text-xs font-semibold text-white shadow-xs hover:bg-navy-raised transition"
                >
                  Join Library
                </button>
              </div>
            )}
          </div>
        </div>
      </header>

      {/* Main Container */}
      <main className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-8 sm:py-12 space-y-12">
        {/* 2. Hero Section */}
        <section className="relative overflow-hidden rounded-window bg-linear-to-b from-navy via-navy to-[#0f1722] p-8 sm:p-14 text-white shadow-window">
          <div className="absolute top-0 right-0 -mr-20 -mt-20 size-96 rounded-full bg-cyan/10 blur-3xl pointer-events-none" />
          <div className="absolute bottom-0 left-1/3 -mb-20 size-80 rounded-full bg-blue-500/10 blur-3xl pointer-events-none" />

          <div className="relative z-10 max-w-3xl">
            <div className="inline-flex items-center gap-2 rounded-full border border-cyan/30 bg-cyan/10 px-3.5 py-1 text-xs font-semibold text-cyan">
              <span className="size-1.5 rounded-full bg-cyan animate-pulse" />
              <span>PS038 Enterprise Academic E-Library Architecture</span>
            </div>

            <h1 className="mt-5 text-3xl sm:text-5xl lg:text-6xl font-black tracking-tight leading-[1.15]">
              Empowering Scholarship with Decoupled <span className="text-cyan">Microservices</span>.
            </h1>

            <p className="mt-5 text-sm sm:text-base text-slate-300 max-w-2xl leading-relaxed">
              Archivalia unites multi-format digital repositories, physical shelf copy tracking, 
              automated overdue penalty assessment, and Razorpay payment integration in a modular 
              Spring Cloud microservice ecosystem.
            </p>

            {/* Action Bar */}
            <div className="mt-8 flex flex-wrap items-center gap-3">
              <button
                type="button"
                onClick={() => onEnterPortal('discover')}
                className="rounded-xl bg-cyan px-6 py-3 text-xs font-bold text-navy shadow-md hover:bg-cyan/90 transition scale-100 hover:scale-105 active:scale-95"
              >
                ✦ Browse Repository
              </button>

              {!user && (
                <div className="flex items-center gap-2">
                  <button
                    type="button"
                    onClick={() => onDemoLogin?.('USER')}
                    className="rounded-xl bg-white/10 px-4 py-3 text-xs font-semibold text-white hover:bg-white/20 transition backdrop-blur-xs border border-white/10"
                  >
                    Demo Student Login
                  </button>
                  <button
                    type="button"
                    onClick={() => onDemoLogin?.('ADMIN')}
                    className="rounded-xl bg-white/10 px-4 py-3 text-xs font-semibold text-white hover:bg-white/20 transition backdrop-blur-xs border border-white/10"
                  >
                    Demo Admin Login
                  </button>
                </div>
              )}
            </div>
          </div>
        </section>

        {/* 3. Live Ecosystem Stats Bar */}
        <section className="rounded-window bg-white border border-slate-200/80 shadow-window p-6 sm:p-8">
          <div className="grid grid-cols-2 md:grid-cols-4 gap-4 sm:gap-6 text-center sm:text-left">
            <div className="rounded-2xl bg-field p-5 border border-slate-200/60 shadow-2xs">
              <span className="text-[11px] font-bold uppercase tracking-wider text-muted">Curated Titles</span>
              <p className="mt-1 text-3xl font-black text-ink">{titlesCount}</p>
              <p className="text-[11px] text-muted">Academic STEM volumes</p>
            </div>
            <div className="rounded-2xl bg-field p-5 border border-slate-200/60 shadow-2xs">
              <span className="text-[11px] font-bold uppercase tracking-wider text-muted">Holding Copies</span>
              <p className="mt-1 text-3xl font-black text-ink">{copiesCount}</p>
              <p className="text-[11px] text-muted">Tracked physical copies</p>
            </div>
            <div className="rounded-2xl bg-field p-5 border border-slate-200/60 shadow-2xs">
              <span className="text-[11px] font-bold uppercase tracking-wider text-emerald-700">Active Circulation</span>
              <p className="mt-1 text-3xl font-black text-ink">{activeLoansCount}</p>
              <p className="text-[11px] text-muted">Real-time student loans</p>
            </div>
            <div className="rounded-2xl bg-field p-5 border border-slate-200/60 shadow-2xs">
              <span className="text-[11px] font-bold uppercase tracking-wider text-sky-700">Service Discovery</span>
              <p className="mt-1 text-3xl font-black text-ink">100%</p>
              <p className="text-[11px] text-muted">Netflix Eureka registration</p>
            </div>
          </div>
        </section>

        {/* 4. Core Features Section */}
        <section id="features" className="rounded-window bg-white border border-slate-200/80 shadow-window p-6 sm:p-10">
          <div className="max-w-3xl">
            <span className="rounded-full bg-field px-3 py-1 text-[10px] font-bold text-muted border border-slate-200 uppercase tracking-wider">
              System Architecture
            </span>
            <h2 className="mt-2 text-2xl sm:text-3xl font-bold text-ink">
              Core Capabilities Engineered for Enterprise Scale
            </h2>
            <p className="mt-2 text-xs sm:text-sm text-muted">
              Built according to rigorous Service-Oriented Architecture (SOA) specifications.
            </p>
          </div>

          <div className="mt-8 grid grid-cols-1 md:grid-cols-3 gap-5">
            {/* Feature 1 */}
            <div className="rounded-2xl border border-slate-200 bg-field p-6 hover:border-slate-300 hover:shadow-xs transition flex flex-col justify-between">
              <div>
                <span className="flex size-9 items-center justify-center rounded-xl bg-sky-50 text-sky-700 font-bold ring-1 ring-sky-200 text-sm">
                  1
                </span>
                <h3 className="mt-3.5 text-sm font-bold text-ink">
                  Stateless Security & RBAC
                </h3>
                <p className="mt-2 text-xs text-muted leading-relaxed">
                  Decoupled authentication service with HMAC-SHA256 JWT generation, BCrypt password hashing, and role-based access control protecting administrative endpoints.
                </p>
              </div>
            </div>

            {/* Feature 2 */}
            <div className="rounded-2xl border border-slate-200 bg-field p-6 hover:border-slate-300 hover:shadow-xs transition flex flex-col justify-between">
              <div>
                <span className="flex size-9 items-center justify-center rounded-xl bg-emerald-50 text-emerald-700 font-bold ring-1 ring-emerald-200 text-sm">
                  2
                </span>
                <h3 className="mt-3.5 text-sm font-bold text-ink">
                  Physical Copy & Barcode Tracking
                </h3>
                <p className="mt-2 text-xs text-muted leading-relaxed">
                  Real-time physical copy allocation, barcode generation, shelf location mapping, and status tracking (AVAILABLE, BORROWED, MAINTENANCE).
                </p>
              </div>
            </div>

            {/* Feature 3 */}
            <div className="rounded-2xl border border-slate-200 bg-field p-6 hover:border-slate-300 hover:shadow-xs transition flex flex-col justify-between">
              <div>
                <span className="flex size-9 items-center justify-center rounded-xl bg-amber-50 text-amber-700 font-bold ring-1 ring-amber-200 text-sm">
                  3
                </span>
                <h3 className="mt-3.5 text-sm font-bold text-ink">
                  Automated Fines & Razorpay Sandbox
                </h3>
                <p className="mt-2 text-xs text-muted leading-relaxed">
                  Automated daily overdue fine calculations, administrative waiver auditing, and Razorpay Sandbox payment gateway order generation and cryptographic verification.
                </p>
              </div>
            </div>
          </div>
        </section>

        {/* 5. Live Curated Catalog Showcase */}
        <section id="catalog" className="rounded-window bg-white border border-slate-200/80 shadow-window p-6 sm:p-10">
          <div className="flex flex-col md:flex-row md:items-end justify-between gap-4 border-b border-slate-100 pb-5">
            <div>
              <span className="rounded-full bg-field px-3 py-1 text-[10px] font-bold text-muted border border-slate-200 uppercase tracking-wider">
                Digital Repository
              </span>
              <h2 className="mt-2 text-2xl sm:text-3xl font-bold text-ink">
                Featured Academic Volumes
              </h2>
              <p className="mt-1 text-xs text-muted">
                Explore textbooks, distributed systems manuals, and engineering references.
              </p>
            </div>

            {/* Category Filter Chips */}
            <div className="flex flex-wrap gap-1.5">
              {categories.map((cat) => (
                <button
                  key={cat}
                  type="button"
                  onClick={() => setSelectedCategory(cat)}
                  className={`rounded-lg px-3 py-1.5 text-xs font-semibold transition cursor-pointer ${
                    selectedCategory === cat
                      ? 'bg-navy text-white shadow-2xs'
                      : 'bg-field text-muted hover:text-ink hover:bg-slate-200/60'
                  }`}
                >
                  {cat}
                </button>
              ))}
            </div>
          </div>

          {/* Book Cards Grid */}
          <div className="mt-8 grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-4 sm:gap-6">
            {filteredBooks.map((book) => (
              <div
                key={book.id || book.title}
                className="group relative flex flex-col justify-between rounded-2xl border border-slate-200/80 bg-field/60 p-4 hover:border-slate-300 hover:bg-white hover:shadow-md transition"
              >
                <div>
                  <div
                    onClick={() => {
                      onSelectBook?.(book.title)
                      onEnterPortal('discover')
                    }}
                    className={`relative aspect-[3/4] w-full rounded-xl bg-gradient-to-br ${
                      book.swatch || 'from-sky-500 to-blue-900'
                    } p-4 text-white shadow-2xs flex flex-col justify-between cursor-pointer group-hover:scale-[1.02] transition-transform`}
                  >
                    <div>
                      <span className="text-[10px] uppercase font-bold tracking-wider opacity-80">
                        {book.groups?.[0] || 'Physical'}
                      </span>
                      <h4 className="mt-1 font-bold text-sm leading-snug line-clamp-3">
                        {book.title}
                      </h4>
                    </div>
                    <div>
                      <p className="text-[11px] opacity-90 truncate">{book.author}</p>
                      <p className="text-[10px] opacity-75">{book.year || 2024}</p>
                    </div>
                  </div>

                  <div className="mt-3">
                    <h3
                      onClick={() => {
                        onSelectBook?.(book.title)
                        onEnterPortal('discover')
                      }}
                      className="font-bold text-sm text-ink truncate hover:text-navy cursor-pointer"
                    >
                      {book.title}
                    </h3>
                    <p className="text-xs text-muted truncate">{book.author}</p>
                  </div>
                </div>

                <div className="mt-4 pt-3 border-t border-slate-100 flex items-center justify-between text-xs">
                  <span className="text-[11px] font-semibold text-emerald-700 bg-emerald-50 px-2 py-0.5 rounded-md border border-emerald-200">
                    {book.copies ? `${book.copies.filter(c => c.status === 'AVAILABLE').length} Available` : 'Available'}
                  </span>
                  <button
                    type="button"
                    onClick={() => {
                      onSelectBook?.(book.title)
                      onEnterPortal('discover')
                    }}
                    className="font-semibold text-navy hover:text-cyan transition cursor-pointer"
                  >
                    Details →
                  </button>
                </div>
              </div>
            ))}
          </div>
        </section>

        {/* 6. Ecosystem Architecture Matrix */}
        <section id="architecture" className="rounded-window bg-white border border-slate-200/80 shadow-window p-6 sm:p-10">
          <div className="max-w-3xl">
            <span className="rounded-full bg-field px-3 py-1 text-[10px] font-bold text-muted border border-slate-200 uppercase tracking-wider">
              Infrastructure Map
            </span>
            <h2 className="mt-2 text-2xl sm:text-3xl font-bold text-ink">
              6-Microservice Distributed Cloud Ecosystem
            </h2>
            <p className="mt-2 text-xs sm:text-sm text-muted">
              Every component is decoupled with Netflix Eureka registration and routed through Spring Cloud Gateway.
            </p>
          </div>

          <div className="mt-8 grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3.5">
            {[
              { name: 'Eureka Service Registry', port: 8761, desc: 'Central service discovery & dynamic heartbeat renewals', status: 'UP' },
              { name: 'Spring Cloud API Gateway', port: 8080, desc: 'Global ingress perimeter routing & CORS handling', status: 'UP' },
              { name: 'Auth & JWT Service', port: 8081, desc: 'BCrypt hashing, RBAC, stateless token verification', status: 'UP' },
              { name: 'Book Catalog Service', port: 8082, desc: 'Multi-format catalog, copy tracking, admin KPI analytics', status: 'UP' },
              { name: 'Borrow Circulation Service', port: 8083, desc: 'Loan lifecycle, checkout, return audit & Feign coordination', status: 'UP' },
              { name: 'Fine & Razorpay Service', port: 8084, desc: 'Overdue fee calculation & Razorpay Sandbox payment orders', status: 'UP' },
              { name: 'React 19 Frontend Web Portal', port: 5173, desc: 'Single-page responsive web client with Tailwind v4', status: 'UP' },
              { name: 'Dual Persistence Layer', port: 3306, desc: 'Zero-config H2 development & MySQL 8.0 production', status: 'UP' },
            ].map((srv, idx) => (
              <div
                key={idx}
                className="rounded-xl border border-slate-200 bg-field p-4 hover:border-slate-300 transition"
              >
                <div className="flex items-center justify-between mb-2">
                  <span className="text-[10px] font-mono text-ink font-bold bg-white px-2 py-0.5 rounded-md border border-slate-200">
                    PORT {srv.port}
                  </span>
                  <span className="flex items-center gap-1.5 rounded-full bg-emerald-50 px-2 py-0.5 text-[10px] font-bold text-emerald-700 border border-emerald-200">
                    <span className="size-1.5 rounded-full bg-emerald-500 animate-pulse" />
                    {srv.status}
                  </span>
                </div>
                <h4 className="text-xs font-bold text-ink">{srv.name}</h4>
                <p className="mt-1 text-[11px] text-muted">{srv.desc}</p>
              </div>
            ))}
          </div>
        </section>

        {/* 7. Call to Action Banner matching Website Navy Theme */}
        <section className="rounded-window bg-linear-to-r from-navy via-navy-raised to-[#151c28] p-8 sm:p-12 text-white text-center shadow-window relative overflow-hidden">
          <div className="absolute -top-16 -left-16 size-80 rounded-full bg-cyan/15 blur-3xl pointer-events-none" />

          <div className="relative z-10 max-w-2xl mx-auto">
            <h3 className="text-2xl sm:text-4xl font-black text-white">
              Ready to Explore Archivalia Digital Libraries?
            </h3>
            <p className="mt-4 text-xs sm:text-sm text-slate-300 leading-relaxed">
              Access the curated university repository, checkout physical and digital volumes, or manage institutional holdings through an enterprise microservice system.
            </p>
            <div className="mt-8 flex flex-wrap justify-center gap-3">
              <button
                type="button"
                onClick={() => onEnterPortal('discover')}
                className="rounded-xl bg-cyan px-7 py-3 text-xs font-bold text-navy shadow-md hover:bg-cyan/90 transition scale-100 hover:scale-105 active:scale-95 cursor-pointer"
              >
                ✦ Enter Library Portal
              </button>
            </div>
          </div>
        </section>
      </main>

      {/* 8. Cohesive Academic Footer */}
      <footer className="border-t border-slate-200/80 bg-white py-8">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 flex flex-col sm:flex-row items-center justify-between gap-4 text-xs text-muted">
          <div className="flex items-center gap-2">
            <span className="font-bold text-ink">Archivalia E-Library System</span>
            <span>·</span>
            <span>PS038 Academic Implementation</span>
          </div>
          <div className="flex items-center gap-3 text-[11px] text-slate-500 flex-wrap justify-center">
            <span>Spring Boot 3.3.4</span>
            <span>•</span>
            <span>Netflix Eureka</span>
            <span>•</span>
            <span>Spring Cloud Gateway</span>
            <span>•</span>
            <span>React 19</span>
            <span>•</span>
            <span>MySQL 8.0</span>
          </div>
        </div>
      </footer>
    </div>
  )
}
