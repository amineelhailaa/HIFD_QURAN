import {Navigate, Route, Routes} from 'react-router-dom'
import Home from './pages/Home.jsx'
import DashboardPage from './pages/DashboardPage.jsx'
import SessionLessonPage from './pages/SessionLessonPage.jsx'
import MemorizationPlanPage from './pages/MemorizationPlanPage.jsx'
import QuranPage from './pages/QuranPage.jsx'
import SurahDetailPage from './pages/SurahDetailPage.jsx'
import RamadanCursor from './components/ui/RamadanCursor.jsx'
import ScrollAtmosphere from './components/ui/ScrollAtmosphere.jsx'
import RequireRole from './routes/RequireRole.jsx'

function App() {
  return (
    <>
      <ScrollAtmosphere />
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/quran" element={<QuranPage />} />
        <Route path="/quran/surahs/:surahRank" element={<SurahDetailPage />} />
        <Route
          path="/dashboard"
          element={(
            <RequireRole role="STUDENT">
              <DashboardPage />
            </RequireRole>
          )}
        />
        <Route
          path="/start-memorizing"
          element={(
            <RequireRole role="STUDENT">
              <MemorizationPlanPage />
            </RequireRole>
          )}
        />
        <Route
          path="/memorization/session/:sessionId"
          element={(
            <RequireRole role="STUDENT">
              <SessionLessonPage />
            </RequireRole>
          )}
        />
        <Route path="/memorization-plan" element={<Navigate to="/start-memorizing" replace />} />
        <Route path="*" element={<Home />} />
      </Routes>
      <RamadanCursor />
    </>
  )
}

export default App
