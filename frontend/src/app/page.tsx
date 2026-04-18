import Link from "next/link";
import { MoveRight } from "lucide-react";

/**
 * Nutridish Landing Page
 * Features a high-performance minimalist hero section.
 */
export default function LandingPage() {
  return (
    <main className="min-h-screen bg-white flex flex-col justify-center items-center text-center p-6 relative overflow-hidden">
      {/* Decorative subtle background accents */}
      <div className="absolute top-[-10%] select-none pointer-events-none left-[-10%] w-[40%] h-[40%] bg-red-100 rounded-full blur-[100px] opacity-60" />
      <div className="absolute bottom-[-10%] select-none pointer-events-none right-[-10%] w-[40%] h-[40%] bg-rose-50 rounded-full blur-[100px] opacity-60" />

      <div className="relative z-10 max-w-3xl flex flex-col items-center">
        <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-red-50 border border-red-100 text-red-600 text-sm font-medium mb-8">
          <span className="w-2 h-2 rounded-full bg-red-500 animate-pulse" />
          NutriDish v2.0
        </div>

        <h1 className="text-5xl md:text-7xl font-extrabold tracking-tight text-neutral-900 mb-6 leading-tight">
          Know exactly <br />
          <span className="text-transparent bg-clip-text bg-gradient-to-r from-red-600 to-rose-400">
            what you eat.
          </span>
        </h1>
        
        <p className="text-lg md:text-xl text-neutral-500 mb-10 max-w-2xl font-light">
          Experience our streamlined Java nutritional analysis engine directly in your browser. 
          Powerful analytics, minimal footprint.
        </p>

        <div className="flex gap-4">
          <Link
            href="/legacy/NutriDish_v2.html"
            className="group inline-flex h-12 items-center justify-center rounded-full bg-red-600 px-8 text-sm font-semibold text-white shadow-lg shadow-red-500/25 transition-all hover:bg-red-500 hover:-translate-y-0.5 active:translate-y-0 focus:outline-none focus:ring-2 focus:ring-red-500 focus:ring-offset-2"
          >
            Launch Analyzer
            <MoveRight className="ml-2 w-4 h-4 transition-transform group-hover:translate-x-1" />
          </Link>
          <a
            href="https://github.com"
            target="_blank"
            rel="noopener noreferrer"
            className="inline-flex h-12 items-center justify-center rounded-full border border-neutral-200 bg-white px-8 text-sm font-semibold text-neutral-900 shadow-sm transition-all hover:bg-neutral-50 hover:-translate-y-0.5 active:translate-y-0 focus:outline-none"
          >
            GitHub
          </a>
        </div>
      </div>
    </main>
  );
}
