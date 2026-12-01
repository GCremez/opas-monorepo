import * as React from 'react';
import { useState } from 'react';
import { Pressable, Text } from 'react-native';
import { useTranslation } from 'react-i18next';
import { BottomSheet } from './ui/BottomSheet';
import { useToast } from './ui/ToastProvider';
import { reportAnswer, type ReportReason, type ReportTarget } from '../api/feedback';
import { track } from '../lib/analytics';

const REASONS: ReportReason[] = ['incorrect', 'offensive', 'unsafe', 'other'];

/**
 * A quiet "Report this answer" link under an AI explanation or a reply draft. Opens a
 * sheet of reasons and sends the report without leaving the app (Google Play
 * AI-Generated Content policy).
 */
export function ReportAnswer({ documentId, target, className = '' }: {
  documentId: string;
  target: ReportTarget;
  className?: string;
}) {
  const { t } = useTranslation();
  const { showToast } = useToast();
  const [open, setOpen] = useState(false);

  const send = async (reason: ReportReason) => {
    setOpen(false);
    try {
      await reportAnswer(documentId, target, reason);
      track('ai_answer_reported', { target, reason });
      showToast(t('report.thanks'));
    } catch {
      showToast(t('report.error'));
    }
  };

  return (
    <>
      <Pressable
        onPress={() => setOpen(true)}
        hitSlop={8}
        accessibilityRole="button"
        className={`self-start py-2 ${className}`}
      >
        <Text className="font-semibold text-label tracking-[0.06em] uppercase text-muted underline">
          {t('report.button')}
        </Text>
      </Pressable>
      <BottomSheet
        visible={open}
        title={t('report.title')}
        actions={REASONS.map((reason) => ({ label: t(`report.${reason}`), onPress: () => send(reason) }))}
        onClose={() => setOpen(false)}
      />
    </>
  );
}
