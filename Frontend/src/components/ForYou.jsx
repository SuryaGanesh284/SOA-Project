import { useState } from 'react'

const curatedSuggestions = [
  { title: 'Designing Data-Intensive Applications', author: 'Martin Kleppmann', rating: 5, swatch: 'from-amber-500 to-orange-950', reason: "Scholar's Pick" },
  { title: 'Clean Architecture', author: 'Robert C. Martin', rating: 5, swatch: 'from-sky-500 to-indigo-900', reason: 'Top Architecture' },
  { title: 'Artificial Intelligence: A Modern Approach', author: 'Stuart Russell', rating: 5, swatch: 'from-purple-500 to-violet-900', reason: 'Core Reference' },
  { title: 'Database System Concepts', author: 'Abraham Silberschatz', rating: 5, swatch: 'from-emerald-400 to-teal-800', reason: 'High Demand' },
]

function ForYou({ onOpen }) {
  const [recommendations] = useState(curatedSuggestions)

  return (
    <section aria-label="For you" className="relative">
      <div className="mb-3 flex items-center justify-between">
        <div className="flex items-center gap-2">
          <h2 className="text-lg font-semibold text-ink">Recommended for You</h2>
          <span className="inline-flex items-center rounded-full bg-sky-50 px-2 py-0.5 text-[10px] font-semibold text-sky-700">
            Curated Picks
          </span>
        </div>
      </div>

      <div className="grid grid-cols-2 gap-4 sm:grid-cols-4">
        {recommendations.slice(0, 4).map((book) => (
          <button
            key={book.title}
            type="button"
            onClick={() => onOpen(book.title)}
            className="group flex flex-col text-left transition-transform hover:-translate-y-1 cursor-pointer"
          >
            <div className={`relative aspect-[3/4] w-full overflow-hidden rounded-xl bg-gradient-to-br ${book.swatch || 'from-sky-400 to-blue-800'} shadow-xs transition-shadow group-hover:shadow-md`}>
              {book.reason && (
                <div className="absolute inset-x-2 top-2">
                  <span className="inline-block max-w-full truncate rounded-md bg-white/90 px-1.5 py-0.5 text-[9px] font-semibold text-slate-800 shadow-xs backdrop-blur-xs">
                    {book.reason}
                  </span>
                </div>
              )}
            </div>
            <h3 className="mt-2.5 truncate text-sm font-semibold text-ink group-hover:text-primary">{book.title}</h3>
            <p className="truncate text-xs text-muted">{book.author}</p>
            <div className="mt-1 flex items-center gap-1.5">
              <p className="text-xs tracking-wide text-amber-400" aria-label={`${book.rating} out of 5 stars`}>
                {'★'.repeat(book.rating || 5)}
                <span className="text-slate-200">{'★'.repeat(5 - (book.rating || 5))}</span>
              </p>
            </div>
          </button>
        ))}
      </div>
    </section>
  )
}

export default ForYou
