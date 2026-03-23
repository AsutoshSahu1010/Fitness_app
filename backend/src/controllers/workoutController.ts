import { Response } from 'express';
import { AuthRequest } from '../middleware/authMiddleware';
import prisma from '../db/prisma';

export const getExercises = async (req: AuthRequest, res: Response): Promise<any> => {
    try {
        const exercises = await prisma.exercise.findMany();
        return res.status(200).json(exercises);
    } catch (error) {
        console.error(error);
        return res.status(500).json({ error: 'Server error retrieving exercises' });
    }
};

export const createExercise = async (req: AuthRequest, res: Response): Promise<any> => {
    try {
        const { name, description, category } = req.body;
        const exercise = await prisma.exercise.create({
            data: { name, description, category }
        });
        return res.status(201).json(exercise);
    } catch (error) {
        console.error(error);
        return res.status(500).json({ error: 'Server error creating exercise' });
    }
};

export const createWorkoutPlan = async (req: AuthRequest, res: Response): Promise<any> => {
    try {
        const userId = req.user?.id;
        const { name, description, exercises } = req.body;

        if (!userId) {
            return res.status(401).json({ error: 'Unauthorized' });
        }

        // `exercises` should be an array of objects: { exerciseId, order, targetSets, targetReps, targetWeight }
        const workoutPlan = await prisma.workoutPlan.create({
            data: {
                name,
                description,
                userId,
                exercises: {
                    create: exercises.map((ex: any) => ({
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
    } catch (error) {
        console.error(error);
        return res.status(500).json({ error: 'Server error creating workout plan' });
    }
};

export const getWorkoutPlans = async (req: AuthRequest, res: Response): Promise<any> => {
    try {
        const userId = req.user?.id;
        if (!userId) {
            return res.status(401).json({ error: 'Unauthorized' });
        }

        const plans = await prisma.workoutPlan.findMany({
            where: { userId },
            include: {
                exercises: {
                    include: { exercise: true },
                    orderBy: { order: 'asc' }
                }
            }
        });

        return res.status(200).json(plans);
    } catch (error) {
        console.error(error);
        return res.status(500).json({ error: 'Server error retrieving workout plans' });
    }
};
