import { Input } from '@/components/ui/input';
import {
  FieldGroup,
  Field,
  FieldLabel,
  FieldError,
} from '@/components/ui/field';
import * as z from 'zod';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import type { User, UserSettingsData } from '@/model/user.ts';
import { useEffect } from 'react';
import { Button } from '@/components/ui/button.tsx';

const formSchema = z.object({
  username: z.string().min(3).max(20),
  firstName: z.string().min(2).max(30),
  lastName: z.string().min(2).max(30),
  email: z.email().min(5).max(50),
});

interface SettingsFormProps {
  onSubmit: (userSettings: UserSettingsData) => void;
  user: User;
}

export function SettingsForm({ user, onSubmit }: SettingsFormProps) {
  const {
    reset,
    handleSubmit,
    register,
    formState: { errors },
  } = useForm<UserSettingsData>({
    resolver: zodResolver(formSchema),
    mode: 'onBlur',
    defaultValues: {
      username: '',
      firstName: '',
      lastName: '',
      email: '',
    },
  });

  useEffect(() => {
    if (user) {
      reset({
        username: user.username,
        firstName: user.firstName,
        lastName: user.lastName,
        email: user.email,
      });
    }
  }, [user, reset]);

  return (
    <form onSubmit={handleSubmit(onSubmit)}>
      <FieldGroup>
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 pt-6">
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
            <FieldLabel htmlFor="email">Email</FieldLabel>
            <Input {...register('email')} id="email" placeholder="Email" />
            <FieldError>{errors.email?.message}</FieldError>
          </Field>
        </div>
      </FieldGroup>

      <Button type="submit" variant="default" className="mt-8 w-full">
        Save
      </Button>
    </form>
  );
}
