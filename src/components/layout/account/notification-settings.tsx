import * as z from 'zod';
import { Controller, useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { useEffect } from 'react';
import { useUpdateProfile } from '@/hooks/profile/use-profile.ts';
import { User, UserSettingsData } from '@/model/user.ts';
import { Checkbox } from '@/components/ui/checkbox.tsx';
import { Label } from '@/components/ui/label.tsx';
import { ProfileSection } from '@/components/layout/profile/profile-section.tsx';
import { FieldGroup } from '@/components/ui/field.tsx';
import { RippleButton } from '@/components/ui/ripple-button.tsx';
import { toast } from 'sonner';

const notificationSchema = z.object({
  inAppNotificationsEnabled: z.boolean(),
  emailNotificationsEnabled: z.boolean(),
});

type NotificationFormData = z.infer<typeof notificationSchema>;

interface NotificationSettingsProps {
  user: User;
}

export function NotificationSettings({ user }: NotificationSettingsProps) {
  const { updateProfile, isPending } = useUpdateProfile(user.id);

  const { control, handleSubmit, reset } = useForm<NotificationFormData>({
    resolver: zodResolver(notificationSchema),
    defaultValues: {
      inAppNotificationsEnabled: user.inAppNotificationsEnabled ?? true,
      emailNotificationsEnabled: user.emailNotificationsEnabled ?? true,
    },
  });

  useEffect(() => {
    reset({
      inAppNotificationsEnabled: user.inAppNotificationsEnabled ?? true,
      emailNotificationsEnabled: user.emailNotificationsEnabled ?? true,
    });
  }, [user, reset]);

  const onSubmit = (data: NotificationFormData) => {
    const fullData: UserSettingsData = {
      username: user.username,
      firstName: user.firstName,
      lastName: user.lastName,
      email: user.email || '',
      favouritesVisibility: user.profile?.favouritesVisibility || 'PUBLIC',
      achievementsVisibility: user.profile?.achievementsVisibility || 'PUBLIC',
      ...data,
    };

    updateProfile(fullData, {
      onSuccess: () => {
        toast.success('Notification settings updated!');
      },
    });
  };

  return (
    <form onSubmit={handleSubmit(onSubmit)}>
      <FieldGroup>
        <ProfileSection title="Notification Preferences">
          <div className="flex flex-col gap-6 pt-6">
            <Controller
              control={control}
              name="inAppNotificationsEnabled"
              render={({ field }) => (
                <div className="flex items-center space-x-3">
                  <Checkbox
                    id="inApp-notifications"
                    checked={field.value}
                    onCheckedChange={field.onChange}
                  />
                  <div className="grid gap-1.5 leading-none">
                    <Label htmlFor="inApp-notifications" className="text-sm font-medium">
                      In-app notifications
                    </Label>
                    <p className="text-sm text-muted-foreground">
                      Receive notifications directly in the platform while you are active.
                    </p>
                  </div>
                </div>
              )}
            />

            <Controller
              control={control}
              name="emailNotificationsEnabled"
              render={({ field }) => (
                <div className="flex items-center space-x-3">
                  <Checkbox
                    id="email-notifications"
                    checked={field.value}
                    onCheckedChange={field.onChange}
                  />
                  <div className="grid gap-1.5 leading-none">
                    <Label htmlFor="email-notifications" className="text-sm font-medium">
                      Email notifications
                    </Label>
                    <p className="text-sm text-muted-foreground">
                      Receive updates and alerts about your account via email.
                    </p>
                  </div>
                </div>
              )}
            />

            <div className="pt-4 flex justify-end">
              <RippleButton type="submit" disabled={isPending}>
                Save preferences
              </RippleButton>
            </div>
          </div>
        </ProfileSection>
      </FieldGroup>
    </form>
  );
}
