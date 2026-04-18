import Link from "next/link";

export default function DemoPage() {
  return (
    <main className="min-h-screen bg-white flex flex-col justify-center items-center text-center p-6">
      <h1 className="text-4xl font-bold bg-clip-text text-transparent bg-gradient-to-r from-red-600 to-rose-400 mb-4">
        NutriDish Demo
      </h1>
      <p className="text-neutral-500 mb-8 max-w-md">
        The web demonstration feature is currently being simplified. Please check back later or start the Java CLI.
      </p>
      <Link
        href="/"
        className="inline-flex h-10 items-center justify-center rounded-full bg-red-50 text-red-600 px-6 font-medium transition-colors hover:bg-red-100"
      >
        Go Back
      </Link>
    </main>
  );
}
