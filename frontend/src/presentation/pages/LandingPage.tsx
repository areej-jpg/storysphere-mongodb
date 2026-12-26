import { Navbar } from '@presentation/components/layout/Navbar';
import { Footer } from '@presentation/components/layout/Footer';
import { Hero } from '@presentation/components/landing/Hero';
import { Features } from '@presentation/components/landing/Features';
import { AboutTeaser } from '@presentation/components/landing/AboutTeaser';

export function LandingPage() {
  return (
    <>
      <Navbar />
      <main>
        <Hero />
        <Features />
        <AboutTeaser />
      </main>
      <Footer />
    </>
  );
}
