import { Router } from 'express';
import { logWorkout, getWorkoutLogs, getAnalytics } from '../controllers/progressController';
import { authenticateToken } from '../middleware/authMiddleware';

const router = Router();

// Apply auth middleware
router.use(authenticateToken);

// Workout Logs
router.post('/log', logWorkout);
router.get('/logs', getWorkoutLogs);

// Analytics
router.get('/analytics', getAnalytics);

export default router;
