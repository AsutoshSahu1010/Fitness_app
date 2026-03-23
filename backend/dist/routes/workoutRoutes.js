"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const express_1 = require("express");
const workoutController_1 = require("../controllers/workoutController");
const authMiddleware_1 = require("../middleware/authMiddleware");
const router = (0, express_1.Router)();
// Apply auth middleware to all routes
router.use(authMiddleware_1.authenticateToken);
// Exercises
router.get('/exercises', workoutController_1.getExercises);
router.post('/exercises', workoutController_1.createExercise);
// Workout Plans
router.get('/plans', workoutController_1.getWorkoutPlans);
router.post('/plans', workoutController_1.createWorkoutPlan);
exports.default = router;
