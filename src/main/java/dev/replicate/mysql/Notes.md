So for this i will be keeping some notes on resources i am using for the replication engine
https://github.com/osheroff/mysql-binlog-connector-java

https://dev.mysql.com/doc/refman/8.4/en/binary-log.html

so first of all i will be making a mysql binary log reader by utilizing the github repo linked above 

1st step i sthe mysql listeener 
we make a replica which is a copy of our database and stays in sync with the original automatically 
The way it does this is mentioned in the documentations below:
https://dev.mysql.com/doc/refman/8.4/en/replication-implementation.html

https://dev.mysql.com/doc/refman/8.4/en/replication-threads.html

i have arrived at a point in the project now that i am getting the events , resuming where we left off in the transaction log file 

what we also need now is logging so 
for this i will be using this library https://www.slf4j.org/manual.html

next thing after support for update insert and delete will be  metadata about the primary key since for now the only primary key it accepts is id https://dev.mysql.com/doc/refman/8.4/en/replication-options-binary-log.html#sysvar_binlog_row_metadata
so we can get that kind of metadata from here about the primary keys 






