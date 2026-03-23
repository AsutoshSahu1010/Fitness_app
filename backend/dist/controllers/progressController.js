"use strict";
var __importDefault = (this && this.__importDefault) || function (mod) {
    return (mod && mod.__esModule) ? mod : { "default": mod };
};
Object.defineProperty(exports, "__esModule", { value: true });
exports.getAnalytics = exports.getWorkoutLogs = exports.logWorkout = void 0;
const prisma_1 = __importDefault(require("../db/prisma"));
const logWorkout = async (req, res) => {
    try {
        const userId = req.user?.id;
        const { workoutPlanId, startTime, endTime, notes, sets } = req.body;
        if (!userId) {
            return res.status(401).json({ error: 'Unauthorized' });
        }
        const log = await prisma_1.default.workoutLog.create({
            data: {
                userId,
                workoutPlanId,
                startTime: startTime ? new Date(startTime) : new Date(),
                endTime: endTime ? new Date(endTime) : null,
                notes,
                sets: {
                    create: sets.map((set) => ({
                        exerciseId: set.exerciseId,
                        setNumber: set.setNumber,
                        reps: set.reps,
                        weight: set.weight,
                        durationSecs: set.durationSecs
                    }))
                }
            },
            include: {
                sets: true
            }
        });
        return res.status(201).json(log);
    }
    catch (error) {
        console.error(error);
        return res.status(500).json({ error: 'Server error logging workout' });
    }
};
exports.logWorkout = logWorkout;
const getWorkoutLogs = async (req, res) => {
    try {
        const userId = req.user?.id;
        if (!userId) {
            return res.status(401).json({ error: 'Unauthorized' });
        }
        const logs = await prisma_1.default.workoutLog.findMany({
            where: { userId },
            include: {
                workoutPlan: true,
                sets: {
                    include: { exercise: true },
                    orderBy: { setNumber: 'asc' }
                }
            },
            orderBy: { startTime: 'desc' }
        });
        return res.status(200).json(logs);
    }
    catch (error) {
        console.error(error);
        return res.status(500).json({ error: 'Server error retrieving workout logs' });
    }
};
exports.getWorkoutLogs = getWorkoutLogs;
const getAnalytics = async (req, res) => {
    try {
        const userId = req.user?.id;
        if (!userId)
            return res.status(401).json({ error: 'Unauthorized' });
        const totalWorkouts = await prisma_1.default.workoutLog.count({ where: { userId } });
        // Simplistic analytics to demonstrate potential of Prisma aggregations
        const logs = await prisma_1.default.workoutLog.findMany({
            where: { userId },
            select: { startTime: true }
        });
        res.status(200).json({
            totalWorkouts,
            logsByDate: logs
        });
    }
    catch (error) {
        console.error(error);
        return res.status(500).json({ error: 'Server error calculating analytics' });
    }
};
exports.getAnalytics = getAnalytics;
