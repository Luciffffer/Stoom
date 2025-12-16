import { Input } from '@/components/ui/input';
import {
  FieldGroup,
  Field,
  FieldLabel,
  FieldError,
  FieldDescription,
} from '@/components/ui/field';
import * as z from 'zod';
import { Controller, useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import type { User, UserSettingsData } from '@/model/user.ts';
import { useEffect } from 'react';
import * as React from 'react';
import { ProfileSection } from '@/components/layout/profile/profile-section.tsx';
import { ToggleGroup, ToggleGroupItem } from '@/components/ui/toggle-group.tsx';

const formSchema = z.object({
  username: z
    .string()
    .min(3, { message: 'Username must be at least 3 characters.' })
    .max(20, { message: 'Username cannot exceed 20 characters.' })
    .regex(/^[a-zA-Z0-9._-]+$/, {
      message: 'Username can only contain letters, numbers, ., _, -',
    }),
  firstName: z
    .string()
    .min(2, { message: 'First name must be at least 2 characters.' })
    .max(30, { message: 'First name cannot exceed 30 characters.' }),
  lastName: z
    .string()
    .min(2, { message: 'Last name must be at least 2 characters.' })
    .max(30, { message: 'Last name cannot exceed 30 characters.' }),
  email: z
    .email({ message: 'Please enter a valid email address.' })
    .min(5, { message: 'Email must be at least 5 characters.' })
    .max(50, { message: 'Email cannot exceed 50 characters.' }),
  favouritesVisibility: z.enum(['PUBLIC', 'FRIENDS', 'PRIVATE']),
  achievementsVisibility: z.enum(['PUBLIC', 'FRIENDS', 'PRIVATE']),
});

interface SettingsFormProps {
  onSubmit: (userSettings: UserSettingsData) => void;
  formRef: React.Ref<HTMLFormElement>;
  user: User;
}

export function SettingsForm({ user, onSubmit, formRef }: SettingsFormProps) {
  const {
    reset,
    handleSubmit,
    register,
    control,
    formState: { errors },
  } = useForm<UserSettingsData>({
    resolver: zodResolver(formSchema),
    mode: 'onBlur',
    defaultValues: {
      username: '',
      firstName: '',
      lastName: '',
      email: '',
      favouritesVisibility: 'PUBLIC',
      achievementsVisibility: 'PUBLIC',
    },
  });

  useEffect(() => {
    if (user) {
      reset({
        username: user.username,
        firstName: user.firstName,
        lastName: user.lastName,
        email: user.email,
        favouritesVisibility: user.profile?.favouritesVisibility,
        achievementsVisibility: user.profile?.achievementsVisibility,
      });
    }
  }, [user, reset]);

  return (
    <form ref={formRef} onSubmit={handleSubmit(onSubmit)}>
      <FieldGroup>
        <ProfileSection title={'Profile settings'}>
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 pt-6">
            <Field>
              <FieldLabel htmlFor="firstName">First Name</FieldLabel>
              <Input
                {...register('firstName')}
                id="firstName"
                placeholder="First Name"
              />
              <FieldError>{errors.firstName?.message}</FieldError>
            </Field>

            <Field>
              <FieldLabel htmlFor="lastName">Last Name</FieldLabel>
              <Input
                {...register('lastName')}
                id="lastName"
                placeholder="Last Name"
              />
              <FieldError>{errors.lastName?.message}</FieldError>
            </Field>

            <Field>
              <FieldLabel htmlFor="username">Username</FieldLabel>
              <Input
                {...register('username')}
                id="username"
                placeholder="Username"
              />
              <FieldError>{errors.username?.message}</FieldError>
            </Field>

            <Field>
              <FieldLabel htmlFor="email">Email</FieldLabel>
              <Input {...register('email')} id="email" placeholder="Email" />
              <FieldError>{errors.email?.message}</FieldError>
            </Field>
          </div>
          <div className="grid grid-cols-1  gap-6 pt-6">
            <Controller
              control={control}
              name="favouritesVisibility"
              render={({ field }) => (
                <Field>
                  <div className="flex items-center justify-between">
                    <FieldLabel>Favourite games visibility</FieldLabel>
                    <ToggleGroup
                      type="single"
                      variant="outline"
                      size="sm"
                      value={field.value}
                      onValueChange={value => value && field.onChange(value)}
                    >
                      <ToggleGroupItem value="PUBLIC">Public</ToggleGroupItem>
                      <ToggleGroupItem value="FRIENDS">Friends</ToggleGroupItem>
                      <ToggleGroupItem value="PRIVATE">Private</ToggleGroupItem>
                    </ToggleGroup>
                  </div>

                  <FieldDescription>
                    Choose who can see your favourite games on your profile.
                  </FieldDescription>
                  <FieldError>
                    {errors.favouritesVisibility?.message}
                  </FieldError>
                </Field>
              )}
            />
            <Controller
              control={control}
              name="achievementsVisibility"
              render={({ field }) => (
                <Field>
                  <div className="flex items-center justify-between">
                    <FieldLabel>Achievements visibility</FieldLabel>
                    <ToggleGroup
                      type="single"
                      variant="outline"
                      size="sm"
                      value={field.value}
                      onValueChange={value => value && field.onChange(value)}
                    >
                      <ToggleGroupItem value="PUBLIC">Public</ToggleGroupItem>
                      <ToggleGroupItem value="FRIENDS">Friends</ToggleGroupItem>
                      <ToggleGroupItem value="PRIVATE">Private</ToggleGroupItem>
                    </ToggleGroup>
                  </div>

                  <FieldDescription>
                    Choose who can see your achievements on on your profile.
                  </FieldDescription>
                  <FieldError>
                    {errors.favouritesVisibility?.message}
                  </FieldError>
                </Field>
              )}
            />
          </div>
        </ProfileSection>
      </FieldGroup>
    </form>
  );
}
