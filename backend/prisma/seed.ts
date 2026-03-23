import { PrismaClient } from '@prisma/client';

const prisma = new PrismaClient();

async function main() {
    console.log('Seeding database with exercises...');

    // Delete existing exercises if any to avoid uniqueness constraint on name
    await prisma.exercise.deleteMany();

    const exercises = [
        {
            name: 'Push Ups',
            description: 'A classic bodyweight exercise that targets your chest, shoulders, and triceps.',
            category: 'Strength',
            muscleGroup: 'Chest',
            equipment: 'None',
            videoUrl: 'https://sample-videos.com/video321/mp4/720/big_buck_bunny_720p_1mb.mp4' // Placeholder video
        },
        {
            name: 'Squats',
            description: 'A fundamental lower body exercise for quads and glutes.',
            category: 'Strength',
            muscleGroup: 'Legs',
            equipment: 'None',
            videoUrl: 'https://sample-videos.com/video321/mp4/720/big_buck_bunny_720p_1mb.mp4'
        },
        {
            name: 'Dumbbell Curls',
            description: 'Isolation exercise targeting the biceps.',
            category: 'Hypertrophy',
            muscleGroup: 'Arms',
            equipment: 'Dumbbells',
            videoUrl: null
        },
        {
            name: 'Running',
            description: 'Steady state cardio for endurance.',
            category: 'Cardio',
            muscleGroup: 'Full Body',
            equipment: 'Treadmill',
            videoUrl: null
        },
        {
            name: 'Plank',
            description: 'Core stabilization exercise.',
            category: 'Core',
            muscleGroup: 'Abs',
            equipment: 'None',
            videoUrl: null
        }
    ];

    for (const ex of exercises) {
        await prisma.exercise.create({
            data: ex
        });
    }

    console.log('Database seeded successfully.');
}

main()
    .catch((e) => {
        console.error(e);
        process.exit(1);
    })
    .finally(async () => {
        await prisma.$disconnect();
    });
