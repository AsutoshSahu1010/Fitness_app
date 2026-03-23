import { Router } from 'express';
import { getExercises, createExercise, createWorkoutPlan, getWorkoutPlans } from '../controllers/workoutController';
import { authenticateToken } from '../middleware/authMiddleware';

const router = Router();

// Apply auth middleware to all routes
router.use(authenticateToken);

// Exercises
router.get('/exercises', getExercises);
router.post('/exercises', createExercise);

// Workout Plans
router.get('/plans', getWorkoutPlans);
router.post('/plans', createWorkoutPlan);

export default router;
