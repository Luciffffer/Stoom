import { useState } from 'react';
import { Skeleton } from '../ui/skeleton';
import { Carousel, CarouselContent, CarouselItem } from '../ui/carousel';

export interface Image {
  url: string;
  altText?: string;
}

interface ImageSelectProps {
  images: Image[];
}

function ImageSelect({ images }: ImageSelectProps) {
  const [selectedImageIndex, setSelectedImageIndex] = useState<number>(0);

  return (
    <div className="w-full max-w-full">
      <div className="relative aspect-video mb-3 w-full">
        {images.length === 0 && (
          <Skeleton className="absolute inset-0 w-full h-full bg-muted rounded-lg" />
        )}

        {images.map((image, index) => (
          <img
            key={index}
            src={image.url}
            alt={image.altText || `Image ${index + 1}`}
            className={`absolute inset-0 w-full h-full object-cover transition-opacity duration-200
              rounded-lg bg-muted ${
                selectedImageIndex === index ? 'opacity-100' : 'opacity-0'
              }`}
            loading={index === 0 ? 'eager' : 'lazy'}
          />
        ))}
      </div>
      <Carousel
        opts={{
          align: 'start',
        }}
        className="w-full"
      >
        <CarouselContent>
          {images.length === 0 &&
            Array.from({ length: 5 }).map((_, index) => (
              <CarouselItem key={index} className="basis-36 mr-3">
                <Skeleton className="bg-muted rounded-lg w-36 aspect-video" />
              </CarouselItem>
            ))}

          {images.map((image, index) => (
            <CarouselItem key={index} className="basis-36">
              <button
                onClick={() => setSelectedImageIndex(index)}
                className="relative group"
              >
                <img
                  src={image.url}
                  alt={image.altText || `Image ${index + 1}`}
                  className={`w-36 object-cover aspect-video rounded-lg bg-muted ${
                    selectedImageIndex === index ? 'grayscale-0' : 'grayscale'
                  }`}
                  loading="lazy"
                />
              </button>
            </CarouselItem>
          ))}
        </CarouselContent>
      </Carousel>
    </div>
  );
}

export default ImageSelect;
