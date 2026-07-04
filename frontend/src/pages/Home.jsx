import {Link} from 'react-router-dom'
import Footer from '../components/layout/Footer.jsx'
import Header from '../components/layout/Header.jsx'
import Button from '../components/ui/Button.jsx'
import QuranPreview from '../components/ui/QuranPreview.jsx'
import CardSection from '../components/sections/CardSection.jsx'
import RecitersSection from '../components/sections/RecitersSection.jsx'
import {icons} from '../assets/icons/index.js'
import quranMoshaf from '../assets/images/quran-moshaf.png'
import useHeroMotion from '../hooks/useHeroMotion.js'
import useInView from '../hooks/useInView.js'
import useAuth from '../auth/useAuth.js'

const methodCards = [
  {
    title: 'Listen and Read',
    text: 'Listen to your selected reciter while following each ayah. Let sound anchor the words in your memory.',
    icon: icons.readAndListen,
  },
  {
    title: 'Recall and Reveal',
    text: 'Recall hidden verses at your before revealing the answer. Retrieval practice deepens retention.',
    icon: icons.recallAndReveal,
  },
  {
    title: 'Test Yourself',
    text: 'Recite from memory, identify your mistakes, and repeat your difficult passages until it holds.',
    icon: icons.testYourself,
  },
]

const featureCards = [
  {
    title: 'Personalized Learning',
    text: 'A rhythm shaped around your pace, goals, and available daily time.',
    icon: icons.personalizedPlan,
  },
  {
    title: 'Daily Progress',
    text: 'A living map of every ayah memorized — and every one still ahead.',
    icon: icons.dailyProgress,
  },
  {
    title: 'Memorization Streak',
    text: 'A lantern that glows with every consecutive day of practice.',
    icon: icons.memorizationStreak,
  },
]

function Home() {
  const heroRef = useHeroMotion()
  const {ref: exploreRef, isVisible: isExploreVisible} = useInView()
  const {authenticated, hasRole} = useAuth()
  const dashboardCta = authenticated && hasRole('STUDENT')

  return (
    <div className="home">
      <Header />
      <main>
        <section className="hero-section" ref={heroRef} aria-labelledby="hero-title">
          <div className="container hero-section__inner">
            <div className="hero-section__content">
              <h1 id="hero-title">
                <span className="hero-section__title-line">Memorize the Quran,</span>
                <span className="hero-section__title-line hero-section__title-line--italic">
                  one meaningful step
                </span>
                <span className="hero-section__title-line hero-section__title-line--light">
                  at a time.
                </span>
              </h1>
              <p>
                Build a lasting memorization habit through guided listening,
                active recall, structured testing, and clear daily progress.
              </p>
              <div className="hero-section__rule" />
              <div className="hero-section__actions">
                <Button as={Link} to={dashboardCta ? '/dashboard' : '/start-memorizing'} variant="primary">
                  {dashboardCta ? 'Open Dashboard' : 'Start Memorizing'}
                </Button>
                <Button variant="outline">Discover the Method</Button>
              </div>
            </div>
            <div className="hero-section__media" aria-hidden="true">
              <img src={quranMoshaf} alt="" />
            </div>
          </div>
          <blockquote className="hero-quote">
            <p dir="rtl">وَلَقَدْ يَسَّرْنَا الْقُرْآنَ لِلذِّكْرِ فَهَلْ مِنْ مُدَّكِرٍ</p>
            <cite>"And We have certainly made the Quran easy to remember." — Al-Qamar: 17</cite>
          </blockquote>
        </section>

        <CardSection
          className="method-section"
          id="method"
          eyebrow="The Method"
          title="How memorization works"
          description="A three-stage approach built on the science of spaced repetition and active recall."
          cards={methodCards}
        />

        <CardSection
          className="features-section"
          id="features"
          eyebrow="All Features"
          title="Everything you need on the journey"
          cards={featureCards}
        />

        <RecitersSection />

        <section
          className={`explore-section manuscript-panel${isExploreVisible ? ' is-visible' : ''}`}
          id="quran"
          ref={exploreRef}
          aria-labelledby="quran-title"
        >
          <div className="container explore-section__inner">
            <div className="explore-section__content">
              <h2 id="quran-title">Explore the full Quran</h2>
              <p>
                Browse all 114 surahs. Read, listen, and begin memorizing from
                wherever calls to you.
              </p>
              <div className="explore-section__stats" aria-label="Quran statistics">
                <span>114 Surahs</span>
                <span>6,236 Ayat</span>
                <span>30 Juz</span>
              </div>
            </div>
            <QuranPreview />
          </div>
        </section>
      </main>
      <Footer />
    </div>
  )
}

export default Home
