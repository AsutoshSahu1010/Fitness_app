"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const express_1 = require("express");
const progressController_1 = require("../controllers/progressController");
const authMiddleware_1 = require("../middleware/authMiddleware");
const router = (0, express_1.Router)();
// Apply auth middleware
router.use(authMiddleware_1.authenticateToken);
// Workout Logs
router.post('/log', progressController_1.logWorkout);
router.get('/logs', progressController_1.getWorkoutLogs);
// Analytics
router.get('/analytics', progressController_1.getAnalytics);
exports.default = router;
