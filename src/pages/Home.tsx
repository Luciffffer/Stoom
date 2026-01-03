import { gameQueries } from '@/api/queries/game';
import Hero from '@/components/layout/home/hero.tsx';
import HomeCarousel from '@/components/layout/home/home-carousel';
import { useQuery } from '@tanstack/react-query';

export default function Home() {
  const { data: games, isLoading, isError } = useQuery(gameQueries.all());

  return (
    <div className="flex flex-col">
      <Hero />
      <HomeCarousel
        games={games || null}
        isLoading={isLoading}
        isError={isError}
      />
      <div className="px-6 my-24">
        <section className="max-w-5xl mx-auto">
          <h2 className="text-center font-bold text-3xl">Who We Are</h2>
          <div className="grid grid-cols-1 md:grid-cols-2 mt-12 text-muted-foreground items-center gap-12">
            <div className="flex flex-col gap-6">
              <p>
                We are Stoom, yes, a Steam knockoff (we know, original name
                right?). Our mission is to provide a platform where gamers can
                discover and enjoy a wide variety of games without the hassle of
                downloading a bulky client. With Stoom, you can browse,
                purchase, and play games directly from your web browser. No
                installations, no updates, just pure gaming fun at your
                fingertips.
              </p>
            </div>
            <img
              src="https://media4.giphy.com/media/v1.Y2lkPTc5MGI3NjExODYzMmExeWI3ZHg5ZmwzYnBoYW5pdmt3eDZxY3doMWl0aHlvYTBxeCZlcD12MV9pbnRlcm5hbF9naWZfYnlfaWQmY3Q9Zw/wnrPKbugw35n7rvELG/giphy.gif"
              alt="Steam train"
              className="w-full aspect-square rounded-lg max-w-md justify-self-center"
            />
          </div>
        </section>
      </div>
    </div>
  );
}
