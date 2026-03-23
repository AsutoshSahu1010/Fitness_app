"use strict";
var __importDefault = (this && this.__importDefault) || function (mod) {
    return (mod && mod.__esModule) ? mod : { "default": mod };
};
Object.defineProperty(exports, "__esModule", { value: true });
exports.getWorkoutPlans = exports.createWorkoutPlan = exports.createExercise = exports.getExercises = void 0;
const prisma_1 = __importDefault(require("../db/prisma"));
const getExercises = async (req, res) => {
    try {
        const exercises = await prisma_1.default.exercise.findMany();
        return res.status(200).json(exercises);
    }
    catch (error) {
        console.error(error);
        return res.status(500).json({ error: 'Server error retrieving exercises' });
    }
};
exports.getExercises = getExercises;
const createExercise = async (req, res) => {
    try {
        const { name, description, category } = req.body;
        const exercise = await prisma_1.default.exercise.create({
            data: { name, description, category }
        });
        return res.status(201).json(exercise);
    }
    catch (error) {
        console.error(error);
        return res.status(500).json({ error: 'Server error creating exercise' });
    }
};
exports.createExercise = createExercise;
const createWorkoutPlan = async (req, res) => {
    try {
        const userId = req.user?.id;
        const { name, description, exercises } = req.body;
        if (!userId) {
            return res.status(401).json({ error: 'Unauthorized' });
        }
        // `exercises` should be an array of objects: { exerciseId, order, targetSets, targetReps, targetWeight }
        const workoutPlan = await prisma_1.default.workoutPlan.create({
            data: {
                name,
                description,
                userId,
                exercises: {
                    create: exercises.map((ex) => ({
                        exerciseId: ex.exerciseId,
                        order: ex.order,
                        targetSets: ex.targetSets,
                        targetReps: ex.targetReps,
                        targetWeight: ex.targetWeight
                    }))
                }
            },
            include: {
                exercises: true
            }
        });
        return res.status(201).json(workoutPlan);
    }
    catch (error) {
        console.error(error);
        return res.status(500).json({ error: 'Server error creating workout plan' });
    }
};
exports.createWorkoutPlan = createWorkoutPlan;
const getWorkoutPlans = async (req, res) => {
    try {
        const userId = req.user?.id;
        if (!userId) {
            return res.status(401).json({ error: 'Unauthorized' });
        }
        const plans = await prisma_1.default.workoutPlan.findMany({
            where: { userId },
            include: {
                exercises: {
                    include: { exercise: true },
                    orderBy: { order: 'asc' }
                }
            }
        });
        return res.status(200).json(plans);
    }
    catch (error) {
        console.error(error);
        return res.status(500).json({ error: 'Server error retrieving workout plans' });
    }
};
exports.getWorkoutPlans = getWorkoutPlans;
