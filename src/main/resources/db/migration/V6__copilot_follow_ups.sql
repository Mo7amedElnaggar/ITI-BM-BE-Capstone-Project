alter table copilot_run add column previous_run_id varchar(64);
alter table copilot_run add column standalone_question text;
alter table copilot_run add constraint copilot_run_previous_run_fk foreign key (previous_run_id) references copilot_run (run_id);

create index copilot_run_previous_run on copilot_run (previous_run_id);
