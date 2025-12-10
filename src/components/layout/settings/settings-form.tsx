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
import * as React from 'react';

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
    <form ref={formRef} onSubmit={handleSubmit(onSubmit)}>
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
    </form>
  );
}
